package pt.vclubroom.identity.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.identity.application.ClubroomNameService;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** Settings › Profile (U-15): my Clubroom name and whether my 42 login shows. From the app only (ApiScopes). */
@RestController
class ClubroomNameController {

    record NameRequest(String handle) { }

    record ShowRequest(boolean show) { }

    private final ClubroomNameService names;

    ClubroomNameController(ClubroomNameService names) {
        this.names = names;
    }

    @GetMapping("/api/me/clubroom-name")
    ClubroomNameService.MyName mine(@AuthenticationPrincipal AuthenticatedUser me) {
        return names.mine(me.userId());
    }

    @PutMapping("/api/me/clubroom-name")
    ClubroomNameService.MyName change(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody NameRequest request) {
        return names.change(me.userId(), request == null ? null : request.handle());
    }

    @PutMapping("/api/me/clubroom-name/forty-two-login")
    ClubroomNameService.MyName showFortyTwoLogin(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody ShowRequest request) {
        return names.chooseShowFortyTwoLogin(me.userId(), request != null && request.show());
    }
}
