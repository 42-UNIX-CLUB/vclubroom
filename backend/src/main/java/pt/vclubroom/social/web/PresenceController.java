package pt.vclubroom.social.web;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.shared.security.AuthenticatedUser;
import pt.vclubroom.social.application.MyStatus;
import pt.vclubroom.social.application.PresenceService;
import pt.vclubroom.social.application.PresenceView;

/** Presence (E32-S06): the app's heartbeat, my status, and others' presence. From the app only (ApiScopes). */
@RestController
class PresenceController {

    record Heartbeat(boolean active) { }

    /** E40-S01: "Show when I'm typing". */
    record Typing(boolean show) { }

    private final PresenceService presence;

    PresenceController(PresenceService presence) {
        this.presence = presence;
    }

    @PutMapping("/api/me/presence")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void presenceHeartbeat(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody Heartbeat beat) {
        presence.heartbeat(me.userId(), beat != null && beat.active());
    }

    @GetMapping("/api/me/status")
    MyStatus myStatus(@AuthenticationPrincipal AuthenticatedUser me) {
        return presence.myStatus(me.userId());
    }

    @PutMapping("/api/me/status")
    MyStatus changeMyStatus(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody MyStatus status) {
        return presence.change(me.userId(), status);
    }

    @GetMapping("/api/me/typing")
    Typing typing(@AuthenticationPrincipal AuthenticatedUser me) {
        return new Typing(presence.typingShown(me.userId()));
    }

    @PutMapping("/api/me/typing")
    Typing changeTyping(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody Typing typing) {
        return new Typing(presence.showTyping(me.userId(), typing != null && typing.show()));
    }

    /** E32-S05: who's around now, for the People view. */
    @GetMapping("/api/presence/active")
    List<pt.vclubroom.social.application.ActivePerson> activeNow(@AuthenticationPrincipal AuthenticatedUser me) {
        return presence.activeNow(me.userId());
    }

    @GetMapping("/api/presence")
    List<PresenceView> presenceOf(@AuthenticationPrincipal AuthenticatedUser me, @RequestParam("userIds") List<UUID> userIds) {
        return presence.of(me.userId(), userIds);
    }
}
