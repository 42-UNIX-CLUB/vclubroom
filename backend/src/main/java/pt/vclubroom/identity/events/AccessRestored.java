package pt.vclubroom.identity.events;

import java.time.Instant;
import java.util.UUID;

/**
 * E37-S06: an admin restored someone's access. method: SIGN_IN_LINK (token goes in the emailed link) or
 * TEMPORARY_PASSWORD (token null).
 */
public record AccessRestored(UUID userId, String method, String token, Instant at) {
}
