package pt.vclubroom.chat.application;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.club.api.ClubCatalog;
import pt.vclubroom.identity.api.Blocks;
import pt.vclubroom.space.api.ChannelType;
import pt.vclubroom.space.api.SpaceAccessPolicy;
import pt.vclubroom.shared.security.Actor;

/**
 * Unread markers for chat channels (E24-S02): the last message each person has seen in each channel. Messages of the
 * current era by someone else after it are unread; before a first visit, the last 7 days count. Counts stop at 100.
 * lastReadMessageId lets the app draw the "New" divider.
 */
@Service
public class ChatReadPositions {

    public record ChatChannelUnread(UUID channelId, int unread, Long lastReadMessageId) { }

    static final int CAP = 100;

    private static final String UNREAD = """
        select c.id as channel_id, r.last_read_message_id,
               (select count(*) from (
                    select 1 from chat.messages m
                    where m.channel_id = c.id and m.era = :era and m.deleted_at is null and m.author_id <> :user
                      and not (m.author_id = any(cast(:blocked as uuid[])))          -- people I blocked (E25-S01)
                      and (m.id > r.last_read_message_id
                           or (r.last_read_message_id is null and m.created_at > now() - interval '7 days'))
                    limit :cap) unread_messages) as unread
        from unnest(cast(:ids as uuid[])) as c(id)
        left join chat.read_positions r on r.user_id = :user and r.channel_id = c.id
        """;

    private static final String MARK_READ = """
        insert into chat.read_positions (user_id, channel_id, last_read_message_id)
        values (:user, :channel, (select coalesce(least(cast(:lastSeen as bigint), max(id)), max(id), 0)
                                  from chat.messages where channel_id = :channel))
        on conflict (user_id, channel_id) do update
            set last_read_message_id = greatest(chat.read_positions.last_read_message_id, excluded.last_read_message_id)
        """;

    private final NamedParameterJdbcTemplate jdbc;
    private final SpaceAccessPolicy access;
    private final ClubCatalog clubs;
    private final Blocks blocks;

    ChatReadPositions(NamedParameterJdbcTemplate jdbc, SpaceAccessPolicy access, ClubCatalog clubs, Blocks blocks) {
        this.jdbc = jdbc;
        this.access = access;
        this.clubs = clubs;
        this.blocks = blocks;
    }

    /** Up to the channel's latest message is read. Never moves backwards. */
    @Transactional
    public void markRead(Actor actor, UUID channelId) {
        markRead(actor, channelId, null);
    }

    /**
     * Up to the last message shown (#376), never past the channel's latest; without one, up to the latest. A message
     * arriving as someone leaves isn't counted as read. Never moves backwards.
     */
    @Transactional
    public void markRead(Actor actor, UUID channelId, Long lastSeenMessageId) {
        access.forChannel(channelId, actor).requireType(ChannelType.CHAT).requireRead();
        jdbc.update(MARK_READ, new MapSqlParameterSource("user", actor.userId()).addValue("channel", channelId)
            .addValue("lastSeen", lastSeenMessageId));
    }

    @Transactional(readOnly = true)
    public List<ChatChannelUnread> unread(Actor actor, UUID clubId) {
        Set<UUID> readable = access.readableChannels(clubId, actor, ChannelType.CHAT);
        if (readable.isEmpty()) {
            return List.of();
        }
        int era = clubs.require(clubId).currentEra();
        Map<UUID, ChatChannelUnread> found = new HashMap<>();
        String blocked = "{" + String.join(",", blocks.blockedBy(actor.userId()).stream().map(UUID::toString).toList()) + "}";
        jdbc.query(UNREAD, new MapSqlParameterSource("era", era).addValue("user", actor.userId()).addValue("cap", CAP)
                .addValue("blocked", blocked)
                .addValue("ids", "{" + String.join(",", readable.stream().map(UUID::toString).toList()) + "}"),
            rs -> {
                UUID id = rs.getObject("channel_id", UUID.class);
                long last = rs.getLong("last_read_message_id");
                Long lastRead = rs.wasNull() ? null : last;                  // read right after its getLong
                found.put(id, new ChatChannelUnread(id, rs.getInt("unread"), lastRead));
            });
        return readable.stream().map(id -> found.getOrDefault(id, new ChatChannelUnread(id, 0, null))).toList();
    }
}
