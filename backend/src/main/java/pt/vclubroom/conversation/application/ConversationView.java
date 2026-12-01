package pt.vclubroom.conversation.application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import pt.vclubroom.identity.api.UserSummary;

/**
 * A conversation as I see it (E27): the other people in it, its last message, how many I haven't read (at most 100),
 * where I stopped reading, and whether I may still write (a direct one: not when we can no longer message each other).
 * createdBy: who started it (in a group, the one who may remove people).
 */
public record ConversationView(UUID id, String kind, String title, List<UserSummary> people, DirectMessageView lastMessage,
                               int unread, Long lastReadMessageId, boolean canWrite, Instant lastMessageAt, UUID createdBy) {
}
