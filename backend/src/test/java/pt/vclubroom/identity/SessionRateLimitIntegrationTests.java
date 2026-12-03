package pt.vclubroom.identity;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pt.vclubroom.TestRequests.user;
import static pt.vclubroom.TestRequests.xsrf;

import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;
import pt.vclubroom.TestRequests;
import pt.vclubroom.TestcontainersConfiguration;
import pt.vclubroom.club.api.JoinPolicy;
import pt.vclubroom.club.application.ClubService;
import pt.vclubroom.club.application.CreateClubCommand;
import pt.vclubroom.club.persistence.ClubRepository;
import pt.vclubroom.membership.api.ClubAuthorization;
import pt.vclubroom.shared.security.Actor;

/** Signed-in browsers have write limits (E25-S03): all changes, and chat messages on top; reads never. Buckets barely refill here. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = {
    "app.rate-limits.session-writes.burst=6", "app.rate-limits.session-writes.per-hour=1",
    "app.rate-limits.chat-messages.burst=2", "app.rate-limits.chat-messages.per-hour=1",
})
class SessionRateLimitIntegrationTests {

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

    private ResultActions write(UUID as, String path, String json) throws Exception {
        return mvc.perform(post(path).with(user(as, false)).with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void chatMessagesHaveTheirOwnStricterBucket() throws Exception {
        UUID founder = UUID.randomUUID();
        UUID clubId = clubs.requestCreation(new Actor(founder, false),
            new CreateClubCommand("Limits " + TestRequests.suffix(), null, null, "Games", List.of())).id();
        clubs.approve(new Actor(UUID.randomUUID(), true), clubId);
        await().atMost(Duration.ofSeconds(10)).until(() -> authorization.isOwner(clubId, founder));
        tx.executeWithoutResult(s -> clubRepository.findById(clubId).orElseThrow().changeJoinPolicy(JoinPolicy.OPEN, Instant.now()));
        String spaces = mvc.perform(get("/api/clubs/{id}/spaces", clubId).with(user(founder, false))).andReturn().getResponse().getContentAsString();
        String chat = JsonPath.<List<String>>read(spaces, "$[0].channels[?(@.type == 'CHAT')].id").getFirst();
        String path = "/api/channels/" + chat + "/messages";

        for (int i = 0; i < 2; i++) {
            write(founder, path, "{\"body\":\"hi " + i + "\",\"clientNonce\":\"" + UUID.randomUUID() + "\"}").andExpect(status().isCreated());
        }
        write(founder, path, "{\"body\":\"one too many\",\"clientNonce\":\"" + UUID.randomUUID() + "\"}")
            .andExpect(status().isTooManyRequests()).andExpect(header().exists("Retry-After"))
            .andExpect(jsonPath("$.code").value("RATE_LIMITED"));
        // The same endpoint with one letter percent-encoded: Spring MVC still routes it here, so it is still limited.
        mvc.perform(post(java.net.URI.create("/api/channels/" + chat + "/%6Dessages")).with(user(founder, false)).with(xsrf(mvc))
                .contentType(MediaType.APPLICATION_JSON).content("{\"body\":\"sneaky\",\"clientNonce\":\"" + UUID.randomUUID() + "\"}"))
            .andExpect(status().isTooManyRequests());
        mvc.perform(get(path).with(user(founder, false))).andExpect(status().isOk());              // reads aren't limited
        write(founder, "/api/notifications/read-all", "").andExpect(status().isNoContent());       // other writes still go
    }

    /** E32-S02: community room messages share the chat-messages bucket. */
    @Test
    void communityRoomMessagesShareTheChatBucket() throws Exception {
        UUID me = UUID.randomUUID();
        for (int i = 0; i < 2; i++) {
            write(me, "/api/community/topics/general/messages", "{\"body\":\"room " + i + "\"}").andExpect(status().isCreated());
        }
        write(me, "/api/community/topics/help/messages", "{\"body\":\"one too many\"}")
            .andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.code").value("RATE_LIMITED"));
        write(me, "/api/notifications/read-all", "").andExpect(status().isNoContent());           // other writes still go
    }

    @Test
    void everyChangeCountsAgainstThePersonsSessionBucket() throws Exception {
        UUID ada = UUID.randomUUID();
        for (int i = 0; i < 6; i++) {
            write(ada, "/api/notifications/read-all", "").andExpect(status().isNoContent());
        }
        write(ada, "/api/notifications/read-all", "").andExpect(status().isTooManyRequests());
        write(UUID.randomUUID(), "/api/notifications/read-all", "").andExpect(status().isNoContent());   // per person
        mvc.perform(get("/api/notifications").with(user(ada, false))).andExpect(status().isOk());
    }
}
