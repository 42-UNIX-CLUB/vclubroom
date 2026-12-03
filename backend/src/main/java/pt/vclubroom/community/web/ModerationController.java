package pt.vclubroom.community.web;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.community.application.ModerationService;
import pt.vclubroom.community.application.ModerationService.ModeratorView;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** Community moderation (E32-S03): removing content (moderators), appointing moderators (admins, under /api/admin). */
@RestController
class ModerationController {

    private final ModerationService moderation;

    ModerationController(ModerationService moderation) {
        this.moderation = moderation;
    }

    /** Whether I moderate the community, so the app shows Remove buttons and the reports queue. */
    @GetMapping("/api/community/moderation")
    Map<String, Boolean> myCommunityModeration(@AuthenticationPrincipal AuthenticatedUser me) {
        return Map.of("moderator", moderation.isModerator(me.userId(), me.actor().admin()));
    }

    @PostMapping("/api/community/posts/{postId}/remove")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeCommunityPost(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("postId") UUID postId) {
        moderation.removePost(me.actor(), postId);
    }

    @PostMapping("/api/community/messages/{messageId}/remove")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeRoomMessage(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("messageId") long messageId) {
        moderation.removeRoomMessage(me.actor(), messageId);
    }

    @GetMapping("/api/admin/community/moderators")
    List<ModeratorView> communityModerators() {
        return moderation.moderators();
    }

    @PutMapping("/api/admin/community/moderators/{login}")
    ModeratorView appointCommunityModerator(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("login") String login) {
        return moderation.appoint(me.actor(), login);
    }

    @DeleteMapping("/api/admin/community/moderators/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void dismissCommunityModerator(@PathVariable("userId") UUID userId) {
        moderation.dismiss(userId);
    }
}
