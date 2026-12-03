package pt.vclubroom.goals.web;

import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.goals.application.GoalBadges;
import pt.vclubroom.goals.application.GoalBadges.Badges;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** Badges (E36-S03): on someone's profile, and my "Show my badges on my profile" setting. */
@RestController
class GoalBadgeController {

    record BadgeSettings(boolean shown) { }

    private final GoalBadges badges;

    GoalBadgeController(GoalBadges badges) {
        this.badges = badges;
    }

    @GetMapping("/api/users/{userId}/badges")
    Badges badges(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("userId") UUID userId) {
        return badges.of(me.userId(), userId);
    }

    @PutMapping("/api/me/badges/settings")
    Badges settings(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody BadgeSettings request) {
        return badges.show(me.userId(), request.shown());
    }
}
