package pt.vclubroom.goals.events;

import java.time.Instant;
import java.util.UUID;

/**
 * E36-S03: someone finished a goal (personal), or the club finished a shared goal (by ticked the last item). Sent once
 * per goal and person, only when the goal's managers kept the announcement on, for a row in the club's chat.
 */
public record GoalFinished(UUID clubId, UUID goalId, String goalTitle, UUID by, boolean shared, Instant at) {
}
