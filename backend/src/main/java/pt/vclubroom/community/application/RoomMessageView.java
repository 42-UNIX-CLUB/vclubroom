package pt.vclubroom.community.application;

import java.time.Instant;
import java.util.UUID;
import pt.vclubroom.identity.api.UserSummary;

/**
 * A message in a topic's live room (E32-S02). A deleted one has no body; hidden: a moderator removed it (E32-S03). The
 * same for every viewer: it's broadcast.
 */
public record RoomMessageView(long id, UUID topicId, UserSummary author, String body, Instant createdAt, boolean deleted, boolean hidden) {
}
