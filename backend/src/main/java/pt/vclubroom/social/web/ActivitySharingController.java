package pt.vclubroom.social.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.shared.security.AuthenticatedUser;
import pt.vclubroom.social.application.ActivitySharing;
import pt.vclubroom.social.application.ActivitySharingService;

/** /api/me/activity-sharing (E30-S01). From the app only, like friends (ApiScopes). */
@RestController
class ActivitySharingController {

    private final ActivitySharingService sharing;

    ActivitySharingController(ActivitySharingService sharing) {
        this.sharing = sharing;
    }

    @GetMapping("/api/me/activity-sharing")
    ActivitySharing getActivitySharing(@AuthenticationPrincipal AuthenticatedUser me) {
        return sharing.get(me.userId());
    }

    @PutMapping("/api/me/activity-sharing")
    ActivitySharing changeActivitySharing(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody ActivitySharing request) {
        return sharing.change(me.userId(), request == null || request.shareWithFriends(),
            request == null ? null : request.shareClosedClubJoins());
    }
}
