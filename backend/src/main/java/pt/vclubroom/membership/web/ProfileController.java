package pt.vclubroom.membership.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.membership.application.ProfileService;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** /api/users/by-login/{login}/profile (E24-S01): a profile page's data, for anyone signed in. */
@RestController
class ProfileController {

    private final ProfileService profiles;

    ProfileController(ProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping("/api/users/by-login/{login}/profile")
    ProfileService.Profile profileByLogin(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("login") String login) {
        return profiles.byLogin(me.actor(), login);
    }
}
