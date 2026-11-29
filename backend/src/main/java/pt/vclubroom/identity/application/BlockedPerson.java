package pt.vclubroom.identity.application;

import java.time.Instant;
import pt.vclubroom.identity.api.UserSummary;

/** Someone I blocked, for Settings › Blocked people (E25-S01). */
public record BlockedPerson(UserSummary person, Instant blockedAt) {
}
