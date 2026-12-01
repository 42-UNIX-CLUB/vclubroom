package pt.vclubroom.social.events;

import java.util.UUID;

/** A request was accepted, by its recipient or by asking back (E26): the sender is told. */
public record FriendRequestAccepted(UUID requestId, UUID senderId, UUID acceptedBy) {
}
