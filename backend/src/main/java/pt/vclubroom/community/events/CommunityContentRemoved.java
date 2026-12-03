package pt.vclubroom.community.events;

import java.time.Instant;
import java.util.UUID;

/** A moderator removed someone's community post, reply or room message (E32-S03); the author is told. kind: POST or MESSAGE. */
public record CommunityContentRemoved(UUID authorId, String kind, String contentId, String topicName, String excerpt,
                                      UUID removedBy, Instant occurredAt) {
}
