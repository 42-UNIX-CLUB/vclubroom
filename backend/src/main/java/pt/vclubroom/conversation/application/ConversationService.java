package pt.vclubroom.conversation.application;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.conversation.events.DirectMessageSent;
import pt.vclubroom.identity.api.Blocks;
import pt.vclubroom.identity.api.UserDirectory;
import pt.vclubroom.identity.api.UserSummary;
import pt.vclubroom.membership.api.ClubAuthorization;
import pt.vclubroom.realtime.api.RealtimePublisher;
import pt.vclubroom.shared.error.ForbiddenException;
import pt.vclubroom.shared.error.InvalidRequestException;
import pt.vclubroom.shared.error.NotFoundException;
import pt.vclubroom.social.api.Friends;

/**
 * Direct messages (E27-S01). Someone may message me if we're friends, or if I accept messages from members of my
 * clubs and we share one; never across a block either way. A refusal reads the same whatever the reason, so it never
 * reveals a block. A conversation whose people can no longer message each other stays readable but read-only.
 * Messages are private to the current participants and pushed only to their own queues.
 */
@Service
public class ConversationService {

    static final int MAX_BODY = 4000;
    static final int PAGE = 50;
    static final int UNREAD_CAP = 100;
    static final String QUEUE = "/queue/conversations";

    private final JdbcTemplate jdbc;
    private final UserDirectory users;
    private final Blocks blocks;
    private final Friends friends;
    private final ClubAuthorization clubs;
    private final RealtimePublisher realtime;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    ConversationService(JdbcTemplate jdbc, UserDirectory users, Blocks blocks, Friends friends, ClubAuthorization clubs,
                        RealtimePublisher realtime, ApplicationEventPublisher events, Clock clock) {
        this.jdbc = jdbc;
        this.users = users;
        this.blocks = blocks;
        this.friends = friends;
        this.clubs = clubs;
        this.realtime = realtime;
        this.events = events;
        this.clock = clock;
    }

    private record Message(long id, UUID conversationId, UUID authorId, String body, Instant createdAt, Instant editedAt,
                           Instant deletedAt) { }

    // --- who may message whom -------------------------------------------------------------------------------------

    /** Whether from may message to: friends, or a shared club when to accepts that; never across a block. */
    @Transactional(readOnly = true)
    public boolean mayMessage(UUID from, UUID to) {
        if (from.equals(to) || blocks.eitherBlocked(from, to)) {
            return false;
        }
        if (friends.areFriends(from, to)) {
            return true;
        }
        if (!settings(to).fromClubMembers()) {
            return false;
        }
        Set<UUID> mine = new HashSet<>(clubs.clubIdsOf(from));
        mine.retainAll(clubs.clubIdsOf(to));
        return !mine.isEmpty();
    }

    @Transactional(readOnly = true)
    public MessagingSettings settings(UUID me) {
        return jdbc.query("select from_club_members from conversation.settings where user_id = ?",
                (rs, n) -> new MessagingSettings(rs.getBoolean(1)), me).stream().findFirst()
            .orElse(new MessagingSettings(false));
    }

    @Transactional
    public MessagingSettings changeSettings(UUID me, boolean fromClubMembers) {
        jdbc.update("""
            insert into conversation.settings (user_id, from_club_members) values (?, ?)
            on conflict (user_id) do update set from_club_members = excluded.from_club_members""", me, fromClubMembers);
        return new MessagingSettings(fromClubMembers);
    }

    // --- conversations --------------------------------------------------------------------------------------------

    /** Finds or starts my direct conversation with one person (groups come with E27-S03). */
    @Transactional
    public ConversationView start(UUID me, List<UUID> userIds) {
        Set<UUID> others = userIds == null ? Set.of() : userIds.stream().filter(id -> id != null && !id.equals(me))
            .collect(Collectors.toSet());
        if (others.size() != 1) {
            throw new InvalidRequestException("CONVERSATION_PEOPLE_INVALID", "Choose one person to message.");
        }
        UUID other = others.iterator().next();
        if (users.findById(other).isEmpty() || !mayMessage(me, other)) {
            throw notAllowed();
        }
        String key = directKey(me, other);
        UUID id = jdbc.query("select id from conversation.conversations where direct_key = ?",
            (rs, n) -> rs.getObject(1, UUID.class), key).stream().findFirst().orElse(null);
        if (id == null) {
            UUID fresh = UUID.randomUUID();
            Timestamp now = now();
            jdbc.update("""
                insert into conversation.conversations (id, kind, direct_key, created_by, created_at) values (?, 'DIRECT', ?, ?, ?)
                on conflict (direct_key) do nothing""", fresh, key, me, now);
            id = jdbc.queryForObject("select id from conversation.conversations where direct_key = ?", UUID.class, key);
            for (UUID person : List.of(me, other)) {
                jdbc.update("""
                    insert into conversation.participants (conversation_id, user_id, joined_at) values (?, ?, ?)
                    on conflict do nothing""", id, person, now);
            }
        }
        return view(me, id);
    }

    /** My conversations, the most recently active first (ones without messages yet: by when they started). */
    @Transactional(readOnly = true)
    public List<ConversationView> mine(UUID me) {
        List<UUID> ids = jdbc.query("""
            select c.id from conversation.conversations c
            join conversation.participants p on p.conversation_id = c.id and p.user_id = ? and p.left_at is null
            order by coalesce(c.last_message_at, c.created_at) desc limit 200""", (rs, n) -> rs.getObject(1, UUID.class), me);
        return ids.stream().map(id -> view(me, id)).toList();
    }

    @Transactional(readOnly = true)
    public ConversationView one(UUID me, UUID conversationId) {
        requireParticipant(me, conversationId);
        return view(me, conversationId);
    }

    // --- messages -------------------------------------------------------------------------------------------------

    /** A page of messages, oldest first, before the given message id (null: the latest page). */
    @Transactional(readOnly = true)
    public List<DirectMessageView> messages(UUID me, UUID conversationId, Long before) {
        requireParticipant(me, conversationId);
        List<Message> page = jdbc.query("""
            select * from conversation.messages where conversation_id = ? and (?::bigint is null or id < ?::bigint)
            order by id desc limit ?""", ConversationService::message, conversationId, before, before, PAGE);
        List<Message> ascending = new ArrayList<>(page);
        java.util.Collections.reverse(ascending);
        return views(ascending);
    }

    @Transactional
    public DirectMessageView send(UUID me, UUID conversationId, String body) {
        requireParticipant(me, conversationId);
        String text = cleaned(body);
        Set<UUID> others = otherParticipants(me, conversationId);
        if (!canWrite(me, others)) {
            throw notAllowed();
        }
        Timestamp now = now();
        Long id = jdbc.queryForObject("""
            insert into conversation.messages (conversation_id, author_id, body, created_at) values (?, ?, ?, ?) returning id""",
            Long.class, conversationId, me, text, now);
        jdbc.update("update conversation.conversations set last_message_at = ? where id = ?", now, conversationId);
        jdbc.update("update conversation.participants set last_read_message_id = ? where conversation_id = ? and user_id = ?",
            id, conversationId, me);                                      // what I write, I've read
        DirectMessageView view = views(List.of(byId(id).orElseThrow())).getFirst();
        push(me, others, "message.created", view);
        events.publishEvent(new DirectMessageSent(id, conversationId, me, others));
        return view;
    }

    @Transactional
    public DirectMessageView edit(UUID me, long messageId, String body) {
        Message message = ownMessage(me, messageId);
        Set<UUID> others = otherParticipants(me, message.conversationId());
        if (!canWrite(me, others)) {
            throw notAllowed();
        }
        jdbc.update("update conversation.messages set body = ?, edited_at = ? where id = ?", cleaned(body), now(), messageId);
        DirectMessageView view = views(List.of(byId(messageId).orElseThrow())).getFirst();
        push(me, others, "message.updated", view);
        return view;
    }

    /** Always allowed for my own messages, even when the conversation became read-only. */
    @Transactional
    public void delete(UUID me, long messageId) {
        Message message = ownMessage(me, messageId);
        jdbc.update("update conversation.messages set deleted_at = coalesce(deleted_at, ?) where id = ?", now(), messageId);
        DirectMessageView view = views(List.of(byId(messageId).orElseThrow())).getFirst();
        push(me, otherParticipants(me, message.conversationId()), "message.deleted", view);
    }

    /** Where I stopped reading: the last message I was shown (never moves back, never past the latest). */
    @Transactional
    public void markRead(UUID me, UUID conversationId, Long lastSeenMessageId) {
        requireParticipant(me, conversationId);
        if (lastSeenMessageId == null) {
            return;
        }
        jdbc.update("""
            update conversation.participants set last_read_message_id = greatest(coalesce(last_read_message_id, 0),
                (select max(id) from conversation.messages where conversation_id = ? and id <= ?))
            where conversation_id = ? and user_id = ?""", conversationId, lastSeenMessageId, conversationId, me);
    }

    // --- helpers --------------------------------------------------------------------------------------------------

    private ConversationView view(UUID me, UUID conversationId) {
        Map<String, Object> c = jdbc.queryForMap("select * from conversation.conversations where id = ?", conversationId);
        Set<UUID> others = otherParticipants(me, conversationId);
        Map<UUID, UserSummary> people = users.findByIds(others);
        Long lastRead = jdbc.queryForObject("""
            select last_read_message_id from conversation.participants where conversation_id = ? and user_id = ?""",
            Long.class, conversationId, me);
        DirectMessageView last = jdbc.query("select * from conversation.messages where conversation_id = ? order by id desc limit 1",
            ConversationService::message, conversationId).stream().findFirst().map(m -> views(List.of(m)).getFirst()).orElse(null);
        Integer unread = jdbc.queryForObject("""
            select count(*) from (select 1 from conversation.messages where conversation_id = ? and author_id <> ?
                                  and deleted_at is null and id > coalesce(?::bigint, 0) limit ?) u""",
            Integer.class, conversationId, me, lastRead, UNREAD_CAP);
        Timestamp lastAt = (Timestamp) c.get("last_message_at");
        return new ConversationView(conversationId, (String) c.get("kind"), (String) c.get("title"),
            others.stream().map(people::get).filter(java.util.Objects::nonNull).toList(), last,
            unread == null ? 0 : unread, lastRead, canWrite(me, others), lastAt == null ? null : lastAt.toInstant());
    }

    /** I may write while I may message everyone else in it (a direct conversation: the other person). */
    private boolean canWrite(UUID me, Set<UUID> others) {
        return !others.isEmpty() && others.stream().allMatch(other -> mayMessage(me, other));
    }

    private void requireParticipant(UUID me, UUID conversationId) {
        Boolean in = jdbc.queryForObject("""
            select exists (select 1 from conversation.participants where conversation_id = ? and user_id = ? and left_at is null)""",
            Boolean.class, conversationId, me);
        if (!Boolean.TRUE.equals(in)) {
            throw new NotFoundException("CONVERSATION_NOT_FOUND", "Conversation not found");
        }
    }

    private Set<UUID> otherParticipants(UUID me, UUID conversationId) {
        return new HashSet<>(jdbc.query("""
            select user_id from conversation.participants where conversation_id = ? and user_id <> ? and left_at is null""",
            (rs, n) -> rs.getObject(1, UUID.class), conversationId, me));
    }

    private Message ownMessage(UUID me, long messageId) {
        Message message = byId(messageId).orElseThrow(() -> new NotFoundException("MESSAGE_NOT_FOUND", "Message not found"));
        requireParticipant(me, message.conversationId());
        if (!message.authorId().equals(me) || message.deletedAt() != null) {
            throw new ForbiddenException("NOT_YOUR_MESSAGE", "You can only change your own messages.");
        }
        return message;
    }

    private Optional<Message> byId(long id) {
        return jdbc.query("select * from conversation.messages where id = ?", ConversationService::message, id).stream().findFirst();
    }

    private void push(UUID me, Collection<UUID> others, String type, DirectMessageView view) {
        realtime.toUser(me, QUEUE, type, view);                         // my other tabs and devices
        others.forEach(other -> realtime.toUser(other, QUEUE, type, view));
    }

    private List<DirectMessageView> views(List<Message> messages) {
        Map<UUID, UserSummary> authors = users.findByIds(messages.stream().map(Message::authorId).collect(Collectors.toSet()));
        return messages.stream().map(m -> new DirectMessageView(m.id(), m.conversationId(), authors.get(m.authorId()),
            m.deletedAt() == null ? m.body() : null, m.createdAt(), m.editedAt(), m.deletedAt() != null)).toList();
    }

    private static Message message(ResultSet rs, int n) throws SQLException {
        Timestamp edited = rs.getTimestamp("edited_at");
        Timestamp deleted = rs.getTimestamp("deleted_at");
        return new Message(rs.getLong("id"), rs.getObject("conversation_id", UUID.class), rs.getObject("author_id", UUID.class),
            rs.getString("body"), rs.getTimestamp("created_at").toInstant(), edited == null ? null : edited.toInstant(),
            deleted == null ? null : deleted.toInstant());
    }

    private static String cleaned(String body) {
        String text = body == null ? "" : body.strip();
        if (text.isEmpty() || text.length() > MAX_BODY) {
            throw new InvalidRequestException("MESSAGE_BODY_INVALID", "Write a message of up to " + MAX_BODY + " characters.");
        }
        return text;
    }

    /** The same answer whatever the reason (not friends, their setting, or a block either way). */
    private static ForbiddenException notAllowed() {
        return new ForbiddenException("MESSAGE_NOT_ALLOWED", "You can't message this person.");
    }

    /** Postgres orders uuids bytewise, Java's compareTo by signed longs: compare the strings, which sort like the bytes. */
    private static String directKey(UUID a, UUID b) {
        String x = a.toString();
        String y = b.toString();
        return x.compareTo(y) < 0 ? x + ":" + y : y + ":" + x;
    }

    private Timestamp now() {
        return Timestamp.from(Instant.now(clock));
    }
}
