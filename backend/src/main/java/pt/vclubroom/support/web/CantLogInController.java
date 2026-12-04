package pt.vclubroom.support.web;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.support.application.SupportService;
import pt.vclubroom.support.application.SupportService.CantLogIn;

/** E37-S06: "I can't log in", from the sign-in page, without being signed in (rate-limited per address). */
@RestController
class CantLogInController {

    private final SupportService support;

    CantLogInController(SupportService support) {
        this.support = support;
    }

    @PostMapping("/api/public/support/cant-log-in")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, String> submit(@RequestBody CantLogIn form) {
        return Map.of("ticket", support.submitCantLogIn(form));
    }
}
