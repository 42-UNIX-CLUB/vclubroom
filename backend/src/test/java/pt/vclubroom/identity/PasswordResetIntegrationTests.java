package pt.vclubroom.identity;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pt.vclubroom.TestRequests.xsrf;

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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import pt.vclubroom.TestRequests;
import pt.vclubroom.TestcontainersConfiguration;
import pt.vclubroom.identity.api.PlatformRole;
import pt.vclubroom.identity.domain.User;
import pt.vclubroom.identity.persistence.UserRepository;

/** E37-S03: "Forgot password?" sends a one-time link by email; the answer is the same whatever the account. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PasswordResetIntegrationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    PasswordEncoder passwords;

    @Autowired
    JdbcTemplate jdbc;

    private ResultActions ask(String loginOrEmail) throws Exception {
        return mvc.perform(post("/api/public/password-reset").with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON)
            .content("{\"loginOrEmail\":\"" + loginOrEmail + "\"}"));
    }

    private ResultActions reset(String token, String password) throws Exception {
        return mvc.perform(post("/api/public/password-reset/confirm").with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON)
            .content("{\"token\":\"" + token + "\",\"newPassword\":\"" + password + "\"}"));
    }

    private ResultActions login(String login, String password) throws Exception {
        String token = UUID.randomUUID().toString();
        return mvc.perform(post("/api/auth/login").cookie(new jakarta.servlet.http.Cookie("XSRF-TOKEN", token)).header("X-XSRF-TOKEN", token)
            .contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"" + login + "\",\"password\":\"" + password + "\"}"));
    }

    private List<String> links(UUID user) {
        return jdbc.queryForList("select link from notification.notifications where recipient_id = ? and type = 'PASSWORD_RESET_LINK'",
            String.class, user);
    }

    @Test
    void aLinkByEmailResetsThePasswordOnce() throws Exception {
        String login = "rst-" + TestRequests.suffix();
        UUID me = users.save(User.createLocal(login, "Rita", login + "@example.test", passwords.encode("old-password-1"),
            PlatformRole.USER, Instant.now())).id();
        ask(login).andExpect(status().isNoContent());
        ask("nobody-" + TestRequests.suffix()).andExpect(status().isNoContent());               // the same answer
        await().atMost(Duration.ofSeconds(10)).until(() -> links(me).size() == 1);
        ask(login + "@example.test").andExpect(status().isNoContent());                          // by email, but within 2 minutes
        Thread.sleep(500);
        org.assertj.core.api.Assertions.assertThat(links(me)).hasSize(1);
        org.assertj.core.api.Assertions.assertThat(jdbc.queryForObject(
            "select in_app or not email_requested from notification.notifications where recipient_id = ? and type = 'PASSWORD_RESET_LINK'",
            Boolean.class, me)).isFalse();                                                        // by email only

        String token = links(me).getFirst().substring("/reset-password?token=".length());
        reset(token, "short").andExpect(jsonPath("$.code").value("WEAK_PASSWORD"));
        reset("not-a-token", "brand-new-pass-1").andExpect(jsonPath("$.code").value("RESET_LINK_INVALID"));
        reset(token, "brand-new-pass-1").andExpect(status().isNoContent());
        reset(token, "another-pass-12").andExpect(jsonPath("$.code").value("RESET_LINK_INVALID"));  // once
        login(login, "brand-new-pass-1").andExpect(status().is2xxSuccessful());
        login(login, "old-password-1").andExpect(status().isUnauthorized());
        await().atMost(Duration.ofSeconds(10)).until(() -> jdbc.queryForObject(
            "select count(*) from notification.notifications where recipient_id = ? and type = 'SIGN_IN_METHOD_CHANGED'", Integer.class, me) == 1);
    }
}
