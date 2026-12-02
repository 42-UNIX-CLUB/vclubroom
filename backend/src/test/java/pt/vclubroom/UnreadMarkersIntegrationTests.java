package pt.vclubroom;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pt.vclubroom.TestRequests.user;
import static pt.vclubroom.TestRequests.xsrf;

import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.support.TransactionTemplate;
import pt.vclubroom.club.api.JoinPolicy;
import pt.vclubroom.club.application.ClubService;
import pt.vclubroom.club.application.CreateClubCommand;
import pt.vclubroom.club.persistence.ClubRepository;
import pt.vclubroom.membership.api.ClubAuthorization;
import pt.vclubroom.shared.security.Actor;

/** Unread markers (E24-S02): per person and channel, forum and chat, current era, never my own, capped, never backwards. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class UnreadMarkersIntegrationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    ClubService clubs;

    @Autowired
    ClubRepository clubRepository;

    @Autowired
    ClubAuthorization authorization;

    @Autowired
    TransactionTemplate tx;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    pt.vclubroom.identity.persistence.UserRepository users;

    private final UUID founder = UUID.randomUUID();
    private final UUID member = UUID.randomUUID();
    private final UUID stranger = UUID.randomUUID();
    private UUID clubId;
    private String forum;
    private String chat;

    @BeforeEach
    void aClubWithAMember() throws Exception {
        clubId = clubs.requestCreation(new Actor(founder, false),
            new CreateClubCommand("Unread " + TestRequests.suffix(), null, null, "Games", List.of())).id();
        clubs.approve(new Actor(UUID.randomUUID(), true), clubId);
        await().atMost(Duration.ofSeconds(10)).until(() -> authorization.isOwner(clubId, founder));
        tx.executeWithoutResult(s -> clubRepository.findById(clubId).orElseThrow().changeJoinPolicy(JoinPolicy.OPEN, Instant.now()));
        send(post("/api/clubs/{id}/join", clubId), member, "{}").andExpect(status().isCreated());
        String spaces = mvc.perform(get("/api/clubs/{id}/spaces", clubId).with(user(founder, false))).andReturn().getResponse().getContentAsString();
        forum = JsonPath.<List<String>>read(spaces, "$[0].channels[?(@.type == 'FORUM')].id").getFirst();
        chat = JsonPath.<List<String>>read(spaces, "$[0].channels[?(@.type == 'CHAT')].id").getFirst();
    }

    private ResultActions send(MockHttpServletRequestBuilder request, UUID as, String json) throws Exception {
        return mvc.perform(request.with(user(as, false)).with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private void publish(UUID as, String title) throws Exception {
        send(post("/api/channels/{id}/posts", forum), as, "{\"title\":\"" + title + "\",\"body\":\"…\"}").andExpect(status().isCreated());
    }

    private void say(UUID as, String body) throws Exception {
        send(post("/api/channels/{id}/messages", chat), as, "{\"body\":\"" + body + "\",\"clientNonce\":\"" + UUID.randomUUID() + "\"}")
            .andExpect(status().isCreated());
    }

    private ResultActions forumUnread(UUID as) throws Exception {
        return mvc.perform(get("/api/clubs/{id}/forum-unread", clubId).with(user(as, false)));
    }

    private ResultActions chatUnread(UUID as) throws Exception {
        return mvc.perform(get("/api/clubs/{id}/chat-unread", clubId).with(user(as, false)));
    }

    @Test
    void othersPostsAndMessagesAreUnreadUntilIOpenTheChannel() throws Exception {
        publish(founder, "One");
        publish(founder, "Two");
        publish(member, "Mine");                                         // never unread for its author
        say(founder, "hello");
        say(member, "hi back");

        forumUnread(member).andExpect(jsonPath("$[?(@.channelId == '" + forum + "')].unread").value(2));
        chatUnread(member).andExpect(jsonPath("$[?(@.channelId == '" + chat + "')].unread").value(1))
            .andExpect(jsonPath("$[?(@.channelId == '" + chat + "')].lastReadMessageId").value((Object) null));

        send(put("/api/channels/{id}/posts/read", forum), member, "").andExpect(status().isNoContent());
        send(put("/api/channels/{id}/messages/read", chat), member, "").andExpect(status().isNoContent());
        forumUnread(member).andExpect(jsonPath("$[?(@.channelId == '" + forum + "')].unread").value(0));
        chatUnread(member).andExpect(jsonPath("$[?(@.channelId == '" + chat + "')].unread").value(0));

        say(founder, "news");
        chatUnread(member).andExpect(jsonPath("$[?(@.channelId == '" + chat + "')].unread").value(1));
        forumUnread(founder).andExpect(jsonPath("$[?(@.channelId == '" + forum + "')].unread").value(1));   // member's post
    }

    /** #376: leaving marks read up to the last message shown, so one that arrived just then stays unread. */
    @Test
    void markingReadStopsAtTheLastMessageShown() throws Exception {
        say(founder, "seen");
        long shown = jdbc.queryForObject("select max(id) from chat.messages where channel_id = ?::uuid", Long.class, chat);
        say(founder, "arrived as I left");
        send(put("/api/channels/{id}/messages/read", chat), member, "{\"lastSeenMessageId\":" + shown + "}").andExpect(status().isNoContent());
        chatUnread(member).andExpect(jsonPath("$[?(@.channelId == '" + chat + "')].unread").value(1))
            .andExpect(jsonPath("$[?(@.channelId == '" + chat + "')].lastReadMessageId").value((int) shown));
        send(put("/api/channels/{id}/messages/read", chat), member, "").andExpect(status().isNoContent());   // no body: the latest
        chatUnread(member).andExpect(jsonPath("$[?(@.channelId == '" + chat + "')].unread").value(0));
    }

    @Test
    void countsStopAtAHundredAndPositionsNeverMoveBackwards() throws Exception {
        jdbc.update("""
            insert into chat.messages (channel_id, space_id, club_id, author_id, era, body, client_nonce, created_at)
            select c.id, c.space_id, ?, ?, 1, 'bulk', gen_random_uuid(), now() from space.channels c, generate_series(1, 120)
            where c.id = ?""", clubId, founder, UUID.fromString(chat));
        long latest = jdbc.queryForObject("select max(id) from chat.messages where channel_id = ?", Long.class, UUID.fromString(chat));
        chatUnread(member).andExpect(jsonPath("$[?(@.channelId == '" + chat + "')].unread").value(100));

        send(put("/api/channels/{id}/messages/read", chat), member, "").andExpect(status().isNoContent());
        jdbc.update("update chat.read_positions set last_read_message_id = last_read_message_id + 1000 where user_id = ?", member);
        send(put("/api/channels/{id}/messages/read", chat), member, "").andExpect(status().isNoContent());
        Long kept = jdbc.queryForObject("select last_read_message_id from chat.read_positions where user_id = ?", Long.class, member);
        org.assertj.core.api.Assertions.assertThat(kept).isGreaterThan(latest);
    }

    @Test
    void onlyReadableChannelsOfTheRightKind() throws Exception {
        // Members-only spaces stay out of a stranger's list; the General space is readable by anyone signed in.
        jdbc.update("update space.spaces set read_level = 'CLUB_MEMBERS' where club_id = ?", clubId);
        forumUnread(stranger).andExpect(jsonPath("$.length()").value(0));
        send(put("/api/channels/{id}/posts/read", forum), stranger, "").andExpect(status().isForbidden());
        send(put("/api/channels/{id}/messages/read", forum), member, "")
            .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.code").value("WRONG_CHANNEL_TYPE"));
    }

    /**
     * E25-S01: someone I blocked raises no unread badge for me (others still see it), and what they do in the forum
     * notifies me no more.
     */
    @Test
    void someoneIBlockedRaisesNoBadgeAndNoNotification() throws Exception {
        UUID me = account("Blocker");
        UUID pest = account("Pest");
        send(post("/api/clubs/{id}/join", clubId), me, "{}").andExpect(status().isCreated());
        send(post("/api/clubs/{id}/join", clubId), pest, "{}").andExpect(status().isCreated());
        String postId = JsonPath.read(send(post("/api/channels/{id}/posts", forum), me, "{\"title\":\"Mine\",\"body\":\"…\"}")
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
        send(put("/api/channels/{id}/messages/read", chat), me, "").andExpect(status().isNoContent());

        send(post("/api/posts/{id}/comments", postId), pest, "{\"body\":\"before the block\"}").andExpect(status().isCreated());
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> mvc.perform(get("/api/notifications").with(user(me, false)))
            .andExpect(jsonPath("$.items[?(@.type == 'NEW_COMMENT')]", org.hamcrest.Matchers.hasSize(1))));

        send(put("/api/me/blocks/{id}", pest), me, "").andExpect(status().isNoContent());
        say(pest, "still here");
        chatUnread(me).andExpect(jsonPath("$[?(@.channelId == '" + chat + "')].unread").value(0));
        chatUnread(member).andExpect(jsonPath("$[?(@.channelId == '" + chat + "')].unread").value(1));   // others see it
        send(post("/api/posts/{id}/comments", postId), pest, "{\"body\":\"after the block\"}").andExpect(status().isCreated());
        Thread.sleep(1500);                                                  // the listener runs after the commit
        mvc.perform(get("/api/notifications").with(user(me, false)))
            .andExpect(jsonPath("$.items[?(@.type == 'NEW_COMMENT')]", org.hamcrest.Matchers.hasSize(1)));
    }

    private UUID account(String name) {
        String login = "ub-" + UUID.randomUUID().toString().substring(0, 8);
        return users.save(pt.vclubroom.identity.domain.User.createLocal(login, name, login + "@example.test", "{noop}x",
            pt.vclubroom.identity.api.PlatformRole.USER, Instant.now())).id();
    }
}
