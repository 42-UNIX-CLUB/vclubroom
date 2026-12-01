package pt.vclubroom.social.application;

import java.time.Instant;
import pt.vclubroom.identity.api.UserSummary;

/** One of my friends (E26-S01). */
public record FriendView(UserSummary person, Instant since) {
}
