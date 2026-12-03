package pt.vclubroom.goals.events;

import java.time.Instant;
import java.util.UUID;

/**
 * E36-S03: someone finished a milestone (personal goals), or the club did (shared goals; by is who ticked it). Sent once
 * per milestone and person, for a marker in the goal's discussion thread.
 */
public record GoalMilestoneReached(UUID clubId, UUID goalId, String goalTitle, UUID threadPostId, UUID itemId, String itemTitle,
                                   UUID by, boolean shared, Instant at) {
}
