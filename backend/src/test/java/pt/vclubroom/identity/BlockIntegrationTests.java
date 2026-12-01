package pt.vclubroom.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pt.vclubroom.TestRequests.user;
import static pt.vclubroom.TestRequests.xsrf;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import pt.vclubroom.TestRequests;
import pt.vclubroom.TestcontainersConfiguration;
import pt.vclubroom.identity.api.Blocks;
import pt.vclubroom.identity.api.PlatformRole;
import pt.vclubroom.identity.domain.User;
import pt.vclubroom.identity.persistence.UserRepository;

/** Blocking (E25-S01): one-way, idempotent, listed for the blocker, and asked by other modules through Blocks. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class BlockIntegrationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    Blocks blocks;

    private User person(String name) {
        String login = "blk-" + TestRequests.suffix();
        return users.save(User.createLocal(login, name, login + "@example.test", "{noop}x", PlatformRole.USER, Instant.now()));
    }

    private ResultActions as(User who, MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.with(user(who.id(), false)).with(xsrf(mvc)));
    }

    @Test
    void aBlockIsOneWayListedAndUndone() throws Exception {
        User ada = person("Ada");
        User bob = person("Bob");
        as(ada, put("/api/me/blocks/{id}", bob.id())).andExpect(status().isNoContent());
        as(ada, put("/api/me/blocks/{id}", bob.id())).andExpect(status().isNoContent());             // idempotent

        as(ada, get("/api/me/blocks")).andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[*].person.id", contains(bob.id().toString())));
        as(bob, get("/api/me/blocks")).andExpect(jsonPath("$", hasSize(0)));                          // bob isn't told
        assertThat(blocks.hasBlocked(ada.id(), bob.id())).isTrue();
        assertThat(blocks.hasBlocked(bob.id(), ada.id())).isFalse();
        assertThat(blocks.eitherBlocked(bob.id(), ada.id())).isTrue();

        as(ada, delete("/api/me/blocks/{id}", bob.id())).andExpect(status().isNoContent());
        assertThat(blocks.eitherBlocked(ada.id(), bob.id())).isFalse();
    }

    @Test
    void nobodyBlocksThemselvesOrSomeoneWhoDoesntExist() throws Exception {
        User ada = person("Ada");
        as(ada, put("/api/me/blocks/{id}", ada.id()))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("CANNOT_BLOCK_YOURSELF"));
        as(ada, put("/api/me/blocks/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
    }
}
