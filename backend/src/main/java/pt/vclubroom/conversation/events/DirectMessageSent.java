package pt.vclubroom.conversation.events;

import java.util.Set;
import java.util.UUID;

/** A new direct message (E27): recipients are the conversation's other current participants. */
public record DirectMessageSent(long messageId, UUID conversationId, UUID authorId, Set<UUID> recipientIds) {
}
