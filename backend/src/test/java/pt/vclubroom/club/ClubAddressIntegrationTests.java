package pt.vclubroom.club;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pt.vclubroom.TestRequests.user;
import static pt.vclubroom.TestRequests.xsrf;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pt.vclubroom.TestRequests;
import pt.vclubroom.TestcontainersConfiguration;
import pt.vclubroom.club.application.ClubService;
import pt.vclubroom.club.application.CreateClubCommand;
import pt.vclubroom.membership.api.ClubAuthorization;
import pt.vclubroom.shared.security.Actor;

/** E04-S05: changing a club's address; old addresses keep working; addresses stay unique. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ClubAddressIntegrationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    ClubService clubs;

    @Autowired
    ClubAuthorization authorization;

    private UUID club(UUID founder, String name) {
        UUID id = clubs.requestCreation(new Actor(founder, false), new CreateClubCommand(name, null, null, "Tech", List.of())).id();
        clubs.approve(new Actor(UUID.randomUUID(), true), id);
        await().atMost(Duration.ofSeconds(10)).until(() -> authorization.isOwner(id, founder));
        return id;
    }

    @Test
    void ownersChangeTheAddressAndOldLinksKeepWorking() throws Exception {
        UUID owner = UUID.randomUUID();
        UUID stranger = UUID.randomUUID();
        String suffix = TestRequests.suffix();
        UUID id = club(owner, "Unix Club " + suffix);
        String old = "unix-club-" + suffix;
        String next = "ft-unix-" + suffix;

        mvc.perform(put("/api/clubs/{id}/slug", id).with(user(stranger, false)).with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON)
            .content("{\"slug\":\"" + next + "\"}")).andExpect(status().isForbidden());
        mvc.perform(put("/api/clubs/{id}/slug", id).with(user(owner, false)).with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON)
            .content("{\"slug\":\"FT_UNIX\"}")).andExpect(jsonPath("$.code").value("INVALID_SLUG"));
        mvc.perform(put("/api/clubs/{id}/slug", id).with(user(owner, false)).with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON)
            .content("{\"slug\":\"" + next + "\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.slug").value(next));

        mvc.perform(get("/api/clubs/{slug}", old).with(user(stranger, false))).andExpect(jsonPath("$.slug").value(next));     // the old one resolves
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> mvc.perform(get("/api/public/clubs/{slug}", old))
            .andExpect(status().isOk()).andExpect(jsonPath("$.slug").value(next)));
        mvc.perform(get("/api/public/clubs/{slug}", next)).andExpect(jsonPath("$.clubId").value(id.toString()));

        // Taken: another club can't use either address; this club can take its old one back.
        UUID other = club(UUID.randomUUID(), "Other " + suffix);
        mvc.perform(put("/api/clubs/{id}/slug", other).with(user(UUID.randomUUID(), true)).with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON)
            .content("{\"slug\":\"" + old + "\"}")).andExpect(jsonPath("$.code").value("SLUG_TAKEN"));
        mvc.perform(put("/api/clubs/{id}/slug", id).with(user(owner, false)).with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON)
            .content("{\"slug\":\"" + old + "\"}")).andExpect(jsonPath("$.slug").value(old));
        mvc.perform(get("/api/clubs/{slug}", next).with(user(stranger, false))).andExpect(jsonPath("$.slug").value(old));
    }
}
