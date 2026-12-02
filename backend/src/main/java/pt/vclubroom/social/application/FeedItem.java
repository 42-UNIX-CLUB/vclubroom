package pt.vclubroom.social.application;

import java.time.Instant;
import java.util.UUID;
import pt.vclubroom.identity.api.UserSummary;

/**
 * One feed item (E30-S02). kind: JOINED_CLUB, POSTED, SCHEDULED_EVENT or NEW_CLUB. link: where it opens in the app.
 * friend: shown because a friend did it (not only because it's in one of my clubs).
 */
public record FeedItem(UUID id, String kind, UserSummary actor, UUID clubId, String clubSlug, String clubName, UUID targetId,
                       String title, String excerpt, String link, Instant at, boolean friend) {
}
