package pt.vclubroom.identity.events;

import java.util.UUID;

/** Someone blocked someone (E25-S01): friendships and waiting friend requests between them end (E26). Never shown to anyone. */
public record UserBlocked(UUID blockerId, UUID blockedId) {
}
