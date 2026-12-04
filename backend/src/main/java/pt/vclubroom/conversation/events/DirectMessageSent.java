package pt.vclubroom.conversation.events;

import java.util.Set;
import java.util.UUID;

/**
 * A new direct message (E27): recipients are the conversation's other current participants. groupTitle: the group's
 * name, or null (a direct conversation, or a group without one); group: whether it's a group (E27-S03).
 */
public record DirectMessageSent(long messageId, UUID conversationId, UUID authorId, Set<UUID> recipientIds, boolean group,
                                String groupTitle, Set<UUID> mentionedIds) {

    /** Without mentions (E38-S03: mentionedIds, the recipients the message mentions; only in groups). */
    public DirectMessageSent(long messageId, UUID conversationId, UUID authorId, Set<UUID> recipientIds, boolean group, String groupTitle) {
        this(messageId, conversationId, authorId, recipientIds, group, groupTitle, Set.of());
    }
}
