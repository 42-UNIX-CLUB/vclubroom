package pt.vclubroom.social.events;

import java.util.UUID;

/** Someone asked someone else to be friends (E26): the recipient is told. */
public record FriendRequestSent(UUID requestId, UUID senderId, UUID recipientId) {
}
