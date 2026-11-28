package pt.vclubroom.identity.web;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.identity.application.TwoFactorService;
import pt.vclubroom.identity.application.TwoFactorSetup;
import pt.vclubroom.identity.application.TwoFactorStatus;
import pt.vclubroom.identity.web.dto.TwoFactorCodeRequest;
import pt.vclubroom.shared.security.AuthenticatedUser;

/**
 * /api/me/two-factor (E23-S01): your authenticator app. From the app only: tokens can't change how you sign in
 * (ApiScopes). Responses that hold recovery codes are the only time those codes are shown.
 */
@RestController
@RequestMapping("/api/me/two-factor")
class TwoFactorController {

    private final TwoFactorService twoFactor;

    TwoFactorController(TwoFactorService twoFactor) {
        this.twoFactor = twoFactor;
    }

    @GetMapping
    TwoFactorStatus twoFactorStatus(@AuthenticationPrincipal AuthenticatedUser me) {
        return twoFactor.status(me.userId());
    }

    /** Starts the setup: a new secret for the app, not on until confirmed. */
    @PostMapping
    TwoFactorSetup startTwoFactor(@AuthenticationPrincipal AuthenticatedUser me) {
        return twoFactor.start(me.userId());
    }

    record RecoveryCodes(List<String> recoveryCodes) {
    }

    @PostMapping("/confirm")
    RecoveryCodes confirmTwoFactor(@AuthenticationPrincipal AuthenticatedUser me,
                                   @Valid @RequestBody TwoFactorCodeRequest request) {
        return new RecoveryCodes(twoFactor.confirm(me.userId(), request.code()));
    }

    @PostMapping("/recovery-codes")
    RecoveryCodes regenerateRecoveryCodes(@AuthenticationPrincipal AuthenticatedUser me,
                                          @Valid @RequestBody TwoFactorCodeRequest request) {
        return new RecoveryCodes(twoFactor.regenerateRecoveryCodes(me.userId(), request.code()));
    }

    /** A body on DELETE: the code proves it's you with your phone, not only someone at your open browser. */
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void turnOffTwoFactor(@AuthenticationPrincipal AuthenticatedUser me, @Valid @RequestBody TwoFactorCodeRequest request) {
        twoFactor.turnOff(me.userId(), request.code());
    }
}
