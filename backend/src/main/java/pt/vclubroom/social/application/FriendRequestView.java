package pt.vclubroom.social.application;

import java.time.Instant;
import java.util.UUID;
import pt.vclubroom.identity.api.UserSummary;

/** A friend request I received or sent (E26-S01). */
public record FriendRequestView(UUID id, UserSummary person, Instant sentAt) {
}
