package pt.vclubroom.identity.events;

import java.time.Instant;
import java.util.UUID;

/** An administrator turned off someone's second factor, for a lost phone (E23-S03): the person is told at once. */
public record TwoFactorReset(UUID userId, UUID resetBy, Instant at) {
}
