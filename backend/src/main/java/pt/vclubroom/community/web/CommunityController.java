package pt.vclubroom.community.web;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.community.application.CommunityPage;
import pt.vclubroom.community.application.CommunityPostView;
import pt.vclubroom.community.application.CommunityService;
import pt.vclubroom.community.application.CommunityThread;
import pt.vclubroom.community.application.TopicView;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** /api/community (E32-S01): the Community tab. From the app only for now (ApiScopes). */
@RestController
class CommunityController {

    record NewCommunityPost(UUID topicId, String body, List<UUID> mediaIds, UUID replyTo, UUID quoteOf) { }

    record Pin(UUID postId) { }

    private final CommunityService community;

    CommunityController(CommunityService community) {
        this.community = community;
    }

    @GetMapping("/api/community/topics")
    List<TopicView> communityTopics() {
        return community.topics();
    }

    @GetMapping("/api/community/posts")
    CommunityPage communityPosts(@AuthenticationPrincipal AuthenticatedUser me,
                                 @RequestParam(name = "topic", required = false) String topic,
                                 @RequestParam(name = "before", required = false) Instant before,
                                 @RequestParam(name = "following", defaultValue = "false") boolean following) {
        return community.posts(me.userId(), topic, before, following);
    }

    @GetMapping("/api/community/posts/{postId}")
    CommunityThread communityThread(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("postId") UUID postId) {
        return community.thread(me.userId(), postId);
    }

    @PostMapping("/api/community/posts")
    @ResponseStatus(HttpStatus.CREATED)
    CommunityPostView publishCommunityPost(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody NewCommunityPost request) {
        return community.publish(me.userId(), request.topicId(), request.body(), request.mediaIds(), request.replyTo(), request.quoteOf());
    }

    @org.springframework.web.bind.annotation.PutMapping("/api/community/posts/{postId}/reactions/{emoji}")
    CommunityPostView reactToCommunityPost(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("postId") UUID postId,
                                           @PathVariable("emoji") String emoji) {
        return community.react(me.userId(), postId, emoji, true);
    }

    @DeleteMapping("/api/community/posts/{postId}/reactions/{emoji}")
    CommunityPostView unreactToCommunityPost(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("postId") UUID postId,
                                             @PathVariable("emoji") String emoji) {
        return community.react(me.userId(), postId, emoji, false);
    }

    /** E32-S08: repost to my followers, or take it back. Both answer the original post. */
    @org.springframework.web.bind.annotation.PutMapping("/api/community/posts/{postId}/repost")
    CommunityPostView repostCommunityPost(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("postId") UUID postId) {
        return community.repost(me.userId(), postId);
    }

    @DeleteMapping("/api/community/posts/{postId}/repost")
    CommunityPostView unrepostCommunityPost(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("postId") UUID postId) {
        return community.unrepost(me.userId(), postId);
    }

    /** E32-S09: someone's pinned community post, or 204. */
    @GetMapping("/api/users/{userId}/pinned-community-post")
    org.springframework.http.ResponseEntity<CommunityPostView> pinnedCommunityPost(@AuthenticationPrincipal AuthenticatedUser me,
                                                                                  @PathVariable("userId") UUID userId) {
        return community.pinnedOf(me.userId(), userId).map(org.springframework.http.ResponseEntity::ok)
            .orElseGet(() -> org.springframework.http.ResponseEntity.noContent().build());
    }

    @org.springframework.web.bind.annotation.PutMapping("/api/me/pinned-community-post")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void pinCommunityPost(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody Pin pin) {
        community.pin(me.userId(), pin == null ? null : pin.postId());
    }

    @DeleteMapping("/api/community/posts/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCommunityPost(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("postId") UUID postId) {
        community.delete(me.userId(), postId);
    }
}
