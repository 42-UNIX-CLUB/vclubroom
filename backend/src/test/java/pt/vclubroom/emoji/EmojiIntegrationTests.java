package pt.vclubroom.emoji;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.support.TransactionTemplate;
import pt.vclubroom.TestRequests;
import pt.vclubroom.TestcontainersConfiguration;
import pt.vclubroom.club.api.JoinPolicy;
import pt.vclubroom.club.application.ClubService;
import pt.vclubroom.club.application.CreateClubCommand;
import pt.vclubroom.club.persistence.ClubRepository;
import pt.vclubroom.identity.api.PlatformRole;
import pt.vclubroom.identity.domain.User;
import pt.vclubroom.identity.persistence.UserRepository;
import pt.vclubroom.membership.api.ClubAuthorization;
import pt.vclubroom.shared.security.Actor;
import pt.vclubroom.media.api.MediaKind;
import pt.vclubroom.media.api.MediaPurpose;
import pt.vclubroom.media.domain.MediaObject;
import pt.vclubroom.media.persistence.MediaObjectRepository;

/** Custom emoji (E39-S01): who manages a set, the name rules, the limit, removal by admins, the Community's set. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class EmojiIntegrationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    ClubService clubs;

    @Autowired
    ClubRepository clubRepository;

    @Autowired
    ClubAuthorization authorization;

    @Autowired
    TransactionTemplate tx;

    @Autowired
    MediaObjectRepository mediaObjects;

    private User person(String name, PlatformRole role) {
        String login = "em-" + TestRequests.suffix();
        return users.save(User.createLocal(login, name, login + "@example.test", "{noop}x", role, Instant.now()));
    }

    private ResultActions as(User who, MockHttpServletRequestBuilder request, String json) throws Exception {
        return mvc.perform(request.with(user(who.id(), who.platformRole() == PlatformRole.ADMIN)).with(xsrf(mvc))
            .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private UUID club(User founder, User... members) throws Exception {
        UUID id = clubs.requestCreation(new Actor(founder.id(), false),
            new CreateClubCommand("Emoji " + TestRequests.suffix(), null, null, "Culture", List.of())).id();
        clubs.approve(new Actor(UUID.randomUUID(), true), id);
        await().atMost(Duration.ofSeconds(10)).until(() -> authorization.isOwner(id, founder.id()));
        tx.executeWithoutResult(s -> clubRepository.findById(id).orElseThrow().changeJoinPolicy(JoinPolicy.OPEN, Instant.now()));
        for (User m : members) {
            as(m, post("/api/clubs/{id}/join", id), "{}").andExpect(status().isCreated());
        }
        return id;
    }

    private UUID image(User owner, String type) {
        var file = MediaObject.pending(owner.id(), MediaPurpose.EMOJI, MediaKind.IMAGE, type, 1000, "party.png", "media-public", Instant.now());
        file.markReady(1000, type);
        return mediaObjects.save(file).id();
    }

    private String body(String name, UUID mediaId) {
        return "{\"name\":\"" + name + "\",\"mediaId\":\"" + mediaId + "\"}";
    }

    @Test
    void ownersManageTheirClubsEmojiAndMembersSeeThem() throws Exception {
        User owner = person("Olga", PlatformRole.USER);
        User ana = person("Ana", PlatformRole.USER);
        User outsider = person("Out", PlatformRole.USER);
        UUID clubId = club(owner, ana);

        String created = as(owner, post("/api/clubs/{id}/emoji", clubId), body(":Party_Parrot:", image(owner, "image/gif")))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("party_parrot"))
            .andExpect(jsonPath("$.url").isNotEmpty()).andReturn().getResponse().getContentAsString();
        as(owner, post("/api/clubs/{id}/emoji", clubId), body("party_parrot", image(owner, "image/png")))
            .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.code").value("EMOJI_NAME_TAKEN"));
        as(owner, post("/api/clubs/{id}/emoji", clubId), body("a", image(owner, "image/png")))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("EMOJI_NAME_INVALID"));
        as(ana, post("/api/clubs/{id}/emoji", clubId), body("mine", image(ana, "image/png")))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("EMOJI_MANAGE_REQUIRED"));

        mvc.perform(get("/api/clubs/{id}/emoji", clubId).with(user(ana.id(), false)))
            .andExpect(jsonPath("$.emoji[0].name").value("party_parrot")).andExpect(jsonPath("$.canManage").value(false))
            .andExpect(jsonPath("$.emoji[0].addedBy").doesNotExist())                                   // managers only
            .andExpect(jsonPath("$.max").value(50));
        mvc.perform(get("/api/clubs/{id}/emoji", clubId).with(user(owner.id(), false)))
            .andExpect(jsonPath("$.emoji[0].addedBy.displayName").value("Olga")).andExpect(jsonPath("$.emoji[0].addedAt").isNotEmpty());
        mvc.perform(get("/api/clubs/{id}/emoji", clubId).with(user(outsider.id(), false))).andExpect(status().isForbidden());

        String id = JsonPath.read(created, "$.id");
        as(ana, delete("/api/emoji/{id}", id), "").andExpect(status().isForbidden());
        as(owner, delete("/api/emoji/{id}", id), "").andExpect(status().isNoContent());
        mvc.perform(get("/api/clubs/{id}/emoji", clubId).with(user(owner.id(), false))).andExpect(jsonPath("$.emoji").isEmpty());
    }

    @Test
    void theCommunitysSetIsForAdminsAndAdminsRemoveAnyEmoji() throws Exception {
        User admin = person("Adm", PlatformRole.ADMIN);
        User owner = person("Olga", PlatformRole.USER);
        UUID clubId = club(owner);
        as(owner, post("/api/community/emoji"), body("nope", image(owner, "image/png"))).andExpect(status().isForbidden());
        as(admin, post("/api/community/emoji"), body("wave_" + TestRequests.suffix().toLowerCase().replaceAll("[^a-z0-9]", ""),
            image(admin, "image/png"))).andExpect(status().isCreated());
        mvc.perform(get("/api/community/emoji").with(user(owner.id(), false))).andExpect(jsonPath("$.canManage").value(false));

        String created = as(owner, post("/api/clubs/{id}/emoji", clubId), body("rude", image(owner, "image/webp")))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        as(admin, delete("/api/emoji/{id}", (String) JsonPath.read(created, "$.id")), "").andExpect(status().isNoContent());
    }

    @Test
    void emojiImagesAreSmallPngGifOrWebp() throws Exception {
        User owner = person("Olga", PlatformRole.USER);
        as(owner, post("/api/media/uploads"),
            "{\"purpose\":\"EMOJI\",\"fileName\":\"big.png\",\"contentType\":\"image/png\",\"sizeBytes\":300000}")
            .andExpect(jsonPath("$.code").value("MEDIA_TOO_LARGE"));
        as(owner, post("/api/media/uploads"),
            "{\"purpose\":\"EMOJI\",\"fileName\":\"x.jpg\",\"contentType\":\"image/jpeg\",\"sizeBytes\":1000}")
            .andExpect(jsonPath("$.code").value("MEDIA_KIND_NOT_ALLOWED"));
    }
}
