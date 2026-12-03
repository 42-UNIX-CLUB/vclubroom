package pt.vclubroom.community;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pt.vclubroom.TestRequests.user;
import static pt.vclubroom.TestRequests.xsrf;

import com.jayway.jsonpath.JsonPath;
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
import pt.vclubroom.TestRequests;
import pt.vclubroom.TestcontainersConfiguration;
import pt.vclubroom.identity.api.PlatformRole;
import pt.vclubroom.identity.domain.User;
import pt.vclubroom.identity.persistence.UserRepository;

/** The Community tab (E32-S01): topics, posts, threaded replies, blocks, deleting, limits. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CommunityIntegrationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    private User person(String name) {
        String login = "cm-" + TestRequests.suffix();
        return users.save(User.createLocal(login, name, login + "@example.test", "{noop}x", PlatformRole.USER, Instant.now()));
    }

    private ResultActions as(User who, MockHttpServletRequestBuilder request, String json) throws Exception {
        return mvc.perform(request.with(user(who.id(), false)).with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String topic(User who, String slug) throws Exception {
        String topics = mvc.perform(get("/api/community/topics").with(user(who.id(), false))).andReturn().getResponse().getContentAsString();
        return JsonPath.<List<String>>read(topics, "$[?(@.slug == '" + slug + "')].id").getFirst();
    }

    private String publish(User who, String json) throws Exception {
        return JsonPath.read(as(who, post("/api/community/posts"), json).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(), "$.id");
    }

    @Test
    void anyonePostsInATopicAndRepliesThreadBelow() throws Exception {
        User ana = person("Ana");
        User rui = person("Rui");
        mvc.perform(get("/api/community/topics").with(user(ana.id(), false)))
            // Other test classes add topics: the seeded four come first, in order, whatever else exists.
            .andExpect(jsonPath("$[*].slug", org.hamcrest.Matchers.containsInRelativeOrder("general", "introductions", "help", "projects")));
        String help = topic(ana, "help");
        String postId = publish(ana, "{\"topicId\":\"" + help + "\",\"body\":\"How do I join a club? " + TestRequests.suffix() + "\"}");
        String replyId = publish(rui, "{\"replyTo\":\"" + postId + "\",\"body\":\"Open its page and press Join.\"}");
        publish(ana, "{\"replyTo\":\"" + replyId + "\",\"body\":\"Thanks!\"}");                     // a reply to a reply: same thread

        mvc.perform(get("/api/community/posts").param("topic", "help").with(user(rui.id(), false)))
            .andExpect(jsonPath("$.items[0].id").value(postId))
            .andExpect(jsonPath("$.items[0].replyCount").value(2))
            .andExpect(jsonPath("$.items[0].topic.slug").value("help"))
            .andExpect(jsonPath("$.items[*].id", not(hasItem(replyId))));                         // replies stay in threads
        mvc.perform(get("/api/community/posts/{id}", postId).with(user(rui.id(), false)))
            .andExpect(jsonPath("$.post.author.displayName").value("Ana"))
            .andExpect(jsonPath("$.post.mine").value(false))
            .andExpect(jsonPath("$.replies", hasSize(2)))
            .andExpect(jsonPath("$.replies[0].body").value("Open its page and press Join."))
            .andExpect(jsonPath("$.replies[1].replyToId").value(replyId))
            .andExpect(jsonPath("$.replies[0].mine").value(true));
        mvc.perform(get("/api/community/posts/{id}", replyId).with(user(rui.id(), false)))
            .andExpect(jsonPath("$.post.id").value(postId));                                     // a reply's link opens its thread
        mvc.perform(get("/api/community/posts").param("topic", "general").with(user(rui.id(), false)))
            .andExpect(jsonPath("$.items[*].id", not(hasItem(postId))));
    }

    @Test
    void postsHaveLimitsAndNeedATopic() throws Exception {
        User ana = person("Ana");
        String general = topic(ana, "general");
        as(ana, post("/api/community/posts"), "{\"topicId\":\"" + general + "\",\"body\":\"   \"}")
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("COMMUNITY_POST_EMPTY"));
        as(ana, post("/api/community/posts"), "{\"topicId\":\"" + general + "\",\"body\":\"" + "x".repeat(501) + "\"}")
            .andExpect(jsonPath("$.code").value("COMMUNITY_POST_TOO_LONG"));
        as(ana, post("/api/community/posts"), "{\"body\":\"No topic\"}").andExpect(jsonPath("$.code").value("COMMUNITY_TOPIC_INVALID"));
        as(ana, post("/api/community/posts"), "{\"topicId\":\"" + general + "\",\"body\":\"" + "é".repeat(500) + "\"}")
            .andExpect(status().isCreated());                                                    // characters, not bytes
    }

    @Test
    void nothingAcrossABlockAndAuthorsDeleteTheirOwn() throws Exception {
        User ana = person("Ana");
        User pest = person("Pest");
        String general = topic(ana, "general");
        String pestPost = publish(pest, "{\"topicId\":\"" + general + "\",\"body\":\"Hello from the pest " + TestRequests.suffix() + "\"}");
        String anaPost = publish(ana, "{\"topicId\":\"" + general + "\",\"body\":\"Ana's post " + TestRequests.suffix() + "\"}");
        as(ana, put("/api/me/blocks/{id}", pest.id()), "").andExpect(status().isNoContent());

        mvc.perform(get("/api/community/posts").with(user(ana.id(), false))).andExpect(jsonPath("$.items[*].id", not(hasItem(pestPost))));
        mvc.perform(get("/api/community/posts").with(user(pest.id(), false))).andExpect(jsonPath("$.items[*].id", not(hasItem(anaPost))));
        mvc.perform(get("/api/community/posts/{id}", pestPost).with(user(ana.id(), false))).andExpect(status().isNotFound());
        as(pest, post("/api/community/posts"), "{\"replyTo\":\"" + anaPost + "\",\"body\":\"hi\"}").andExpect(status().isNotFound());

        as(pest, delete("/api/community/posts/{id}", anaPost), "").andExpect(status().isForbidden());
        as(ana, delete("/api/community/posts/{id}", anaPost), "").andExpect(status().isNoContent());
        mvc.perform(get("/api/community/posts").with(user(ana.id(), false))).andExpect(jsonPath("$.items[*].id", not(hasItem(anaPost))));
    }

    @Test
    void adminsManageTopics() throws Exception {
        User ana = person("Ana");
        UUID admin = UUID.randomUUID();
        String name = "Games " + TestRequests.suffix();
        mvc.perform(post("/api/admin/community/topics").with(user(ana.id(), false)).with(xsrf(mvc))
            .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Nope\"}")).andExpect(status().isForbidden());
        String created = mvc.perform(post("/api/admin/community/topics").with(user(admin, true)).with(xsrf(mvc))
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"" + name + "\",\"description\":\"Play\"}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(created, "$.id");
        String slug = JsonPath.read(created, "$.slug");
        mvc.perform(get("/api/community/topics").with(user(ana.id(), false))).andExpect(jsonPath("$[*].slug", hasItem(slug)));

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/admin/community/topics/{id}", id)
                .with(user(admin, true)).with(xsrf(mvc)).contentType(MediaType.APPLICATION_JSON).content("{\"archived\":true}"))
            .andExpect(jsonPath("$.archived").value(true)).andExpect(jsonPath("$.slug").value(slug));
        mvc.perform(get("/api/community/topics").with(user(ana.id(), false))).andExpect(jsonPath("$[*].slug", not(hasItem(slug))));
        as(ana, post("/api/community/posts"), "{\"topicId\":\"" + id + "\",\"body\":\"late\"}")
            .andExpect(jsonPath("$.code").value("COMMUNITY_TOPIC_INVALID"));
    }

    @Test
    void anyEmojiReactsToAPostOnce() throws Exception {
        User ana = person("Ana");
        User rui = person("Rui");
        String postId = publish(ana, "{\"topicId\":\"" + topic(ana, "general") + "\",\"body\":\"React to me " + TestRequests.suffix() + "\"}");
        as(rui, put("/api/community/posts/{id}/reactions/{emoji}", postId, "👩‍💻"), "").andExpect(status().isOk());
        as(rui, put("/api/community/posts/{id}/reactions/{emoji}", postId, "👩‍💻"), "")                     // again: still one
            .andExpect(jsonPath("$.reactionCounts['👩‍💻']").value(1)).andExpect(jsonPath("$.myReactions[0]").value("👩‍💻"));
        as(ana, put("/api/community/posts/{id}/reactions/{emoji}", postId, "🎉"), "").andExpect(jsonPath("$.reactionCounts['🎉']").value(1));
        as(rui, put("/api/community/posts/{id}/reactions/{emoji}", postId, "hi"), "").andExpect(jsonPath("$.code").value("UNKNOWN_REACTION"));
        mvc.perform(get("/api/community/posts/{id}", postId).with(user(ana.id(), false)))
            .andExpect(jsonPath("$.post.reactionCounts['👩‍💻']").value(1))
            .andExpect(jsonPath("$.post.myReactions[0]").value("🎉"));
        as(rui, delete("/api/community/posts/{id}/reactions/{emoji}", postId, "👩‍💻"), "")
            .andExpect(jsonPath("$.myReactions", hasSize(0)));
    }

    /** E32-S08: reposts reach followers once, quotes embed the post, removed originals show as removed. */
    @Test
    void repostsReachFollowersAndQuotesEmbedThePost() throws Exception {
        User ana = person("Ana");
        User rui = person("Rui");
        User fan = person("Fan");
        String postId = publish(ana, "{\"topicId\":\"" + topic(ana, "projects") + "\",\"body\":\"My new project " + TestRequests.suffix() + "\"}");
        as(fan, put("/api/users/{id}/follow", rui.id()), "").andExpect(status().isOk());

        as(rui, put("/api/community/posts/{id}/repost", postId), "").andExpect(jsonPath("$.repostCount").value(1))
            .andExpect(jsonPath("$.repostedByMe").value(true));
        as(rui, put("/api/community/posts/{id}/repost", postId), "").andExpect(jsonPath("$.repostCount").value(1));   // once
        mvc.perform(get("/api/community/posts").param("following", "true").with(user(fan.id(), false)))
            .andExpect(jsonPath("$.items[0].author.id").value(rui.id().toString()))
            .andExpect(jsonPath("$.items[0].repostOf.id").value(postId));
        mvc.perform(get("/api/community/posts").with(user(fan.id(), false)))                      // Everything: the post once
            .andExpect(jsonPath("$.items[?(@.repostOf != null)]", hasSize(0)));

        String quote = JsonPath.read(as(fan, post("/api/community/posts"), "{\"body\":\"Look at this!\",\"quoteOf\":\"" + postId + "\"}")
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
        mvc.perform(get("/api/community/posts/{id}", quote).with(user(rui.id(), false)))
            .andExpect(jsonPath("$.post.quoteOf.id").value(postId))
            .andExpect(jsonPath("$.post.topic.slug").value("projects"));                          // the quoted post's topic

        as(ana, delete("/api/community/posts/{id}", postId), "").andExpect(status().isNoContent());
        mvc.perform(get("/api/community/posts/{id}", quote).with(user(rui.id(), false)))
            .andExpect(jsonPath("$.post.quoteOf.deleted").value(true))
            .andExpect(jsonPath("$.post.quoteOf.body").doesNotExist());
        as(rui, delete("/api/community/posts/{id}/repost", postId), "").andExpect(jsonPath("$.repostedByMe").value(false));
    }
}
