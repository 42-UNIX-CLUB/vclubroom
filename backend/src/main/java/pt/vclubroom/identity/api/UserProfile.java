package pt.vclubroom.identity.api;

import java.time.Instant;
import java.util.UUID;

/** What a profile page shows about the person themselves (E24-S01). active false: a disabled account. */
public record UserProfile(UUID id, String login, String displayName, String avatarUrl, String bio, Instant joinedAt,
                          boolean active, AccountLabel label, String fortyTwoLogin) {

    public UserProfile(UUID id, String login, String displayName, String avatarUrl, String bio, Instant joinedAt, boolean active) {
        this(id, login, displayName, avatarUrl, bio, joinedAt, active, null, null);
    }
}
