package pt.vclubroom.identity.events;

import java.time.Instant;
import java.util.UUID;

/**
 * E37-S01: someone's ways to sign in changed. change: FORTY_TWO_LINKED, FORTY_TWO_UNLINKED, PASSWORD_SET,
 * PASSWORD_CHANGED or PASSWORD_REMOVED; ftLogin is the 42 login concerned, when there is one.
 */
public record SignInMethodChanged(UUID userId, String change, String ftLogin, Instant at) {
}
