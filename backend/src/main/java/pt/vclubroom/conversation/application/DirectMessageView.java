package pt.vclubroom.conversation.application;

import java.time.Instant;
import java.util.UUID;
import pt.vclubroom.identity.api.UserSummary;

/**
 * One direct message (E27). The same for every participant, so it can be pushed as is. Deleted: body null. system: a line
 * the app writes in a group ("Ada added Bob"), shown differently and never edited.
 */
public record DirectMessageView(long id, UUID conversationId, UserSummary author, String body, Instant createdAt,
                                Instant editedAt, boolean deleted, boolean system) {
}
