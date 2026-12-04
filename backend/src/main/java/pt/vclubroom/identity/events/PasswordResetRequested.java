package pt.vclubroom.identity.events;

import java.time.Instant;
import java.util.UUID;

/** E37-S03: someone asked to reset their password; token goes in the emailed link (/reset-password?token=…). */
public record PasswordResetRequested(UUID userId, String token, Instant expiresAt) {
}
