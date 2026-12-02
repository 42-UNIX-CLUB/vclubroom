package pt.vclubroom.social;

import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.test.web.servlet.MockMvc;
import pt.vclubroom.TestRequests;
import pt.vclubroom.TestcontainersConfiguration;
import pt.vclubroom.identity.api.PlatformRole;
import pt.vclubroom.identity.domain.User;
import pt.vclubroom.identity.persistence.UserRepository;
import pt.vclubroom.membership.api.ClubAuthorization;

/**
 * The community club (E30-S03): only admins create it, once; it's active and open at once with the admin as owner; its
 * public spaces take posts from anyone signed in; it comes first in the directory with a badge; its posts reach every
 * feed. One test: there is only ever one community club.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CommunityClubIntegrationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    ClubAuthorization authorization;

    private User person(String name) {
        String login = "community-" + TestRequests.suffix();
        return users.save(User.createLocal(login, name, login + "@example.test", "{noop}x", PlatformRole.USER, Instant.now()));
    }

    @Test
    void anAdminCreatesTheCommunityClubOnceAndEveryoneCanPostInIt() throws Exception {
        UUID admin = UUID.randomUUID();
        User stranger = person("Sam Stranger");
        User reader = person("Rita Reader");

        mvc.perform(post("/api/admin/community").with(user(stranger.id(), false)).with(xsrf(mvc))).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/community").with(user(admin, true))).andExpect(status().isNoContent());

        String created = mvc.perform(post("/api/admin/community").with(user(admin, true)).with(xsrf(mvc)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.joinPolicy").value("OPEN"))
            .andReturn().getResponse().getContentAsString();
        String clubId = JsonPath.read(created, "$.id");
        String slug = JsonPath.read(created, "$.slug");
        mvc.perform(post("/api/admin/community").with(user(admin, true)).with(xsrf(mvc)))
            .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.code").value("COMMUNITY_EXISTS"));
        mvc.perform(get("/api/admin/community").with(user(admin, true))).andExpect(jsonPath("$.slug").value(slug));
        await().atMost(Duration.ofSeconds(10)).until(() -> authorization.isOwner(UUID.fromString(clubId), admin));

        // Its spaces: public to read and to post in, for anyone signed in.
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> mvc.perform(get("/api/clubs/{id}/spaces", clubId).with(user(stranger.id(), false)))
            .andExpect(jsonPath("$[*].name", contains("General", "Introductions", "Help"))));
        String spaces = mvc.perform(get("/api/clubs/{id}/spaces", clubId).with(user(stranger.id(), false))).andReturn().getResponse().getContentAsString();
        String intro = JsonPath.<List<String>>read(spaces, "$[1].channels[?(@.type == 'FORUM')].id").getFirst();
        mvc.perform(post("/api/channels/{id}/posts", intro).with(user(stranger.id(), false)).with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Hi, I'm Sam\",\"body\":\"New here\"}"))
            .andExpect(status().isCreated());

        // First in the directory, with the badge.
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> mvc.perform(get("/api/public/clubs").param("sort", "name"))
            .andExpect(jsonPath("$.items[0].slug").value(slug))
            .andExpect(jsonPath("$.items[0].official").value(true)));
        mvc.perform(get("/api/public/clubs/{slug}", slug)).andExpect(jsonPath("$.official").value(true));

        // Its posts reach everyone's feed, members or not.
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> mvc.perform(get("/api/me/feed").with(user(reader.id(), false)))
            .andExpect(jsonPath("$.items[*].title", hasItem("Hi, I'm Sam"))));
    }
}
