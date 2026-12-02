package pt.vclubroom.identity.events;

import java.time.Instant;
import java.util.UUID;

/**
 * An account's code checks locked for the third time within a day (#376): someone may be guessing codes, password in
 * hand. Admins are told; lockouts counts them in that day.
 */
public record TwoFactorLockedOutRepeatedly(UUID userId, int lockouts, Instant at) {
}
