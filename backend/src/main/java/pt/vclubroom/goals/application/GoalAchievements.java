package pt.vclubroom.goals.application;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.goals.events.GoalFinished;
import pt.vclubroom.goals.events.GoalMilestoneReached;

/**
 * What finishing means (E36-S03): milestone markers, finished goals (recorded once, so an undo and redo never repeats
 * them) and badges per club. Badge rules, from the design review:
 * <ul>
 *   <li>FIRST_FINISH: your first finished goal in the club; FINISHER: five.</li>
 *   <li>EARLY_BIRD: finishing (your part of) a goal at least 3 days before its last due date.</li>
 *   <li>STREAK_7/30/100: a challenge's current streak reaching that many periods.</li>
 *   <li>Shared goals credit those who ticked at least one of its items before it was complete.</li>
 * </ul>
 * Runs inside the caller's transaction.
 */
@Component
class GoalAchievements {

    static final int FINISHER_GOALS = 5;
    static final int EARLY_DAYS = 3;
    private static final int[] STREAK_TIERS = {7, 30, 100};

    private final NamedParameterJdbcTemplate jdbc;
    private final ApplicationEventPublisher events;

    GoalAchievements(NamedParameterJdbcTemplate jdbc, ApplicationEventPublisher events) {
        this.jdbc = jdbc;
        this.events = events;
    }

    /** After an item was ticked done by someone. */
    void itemDone(UUID clubId, UUID goalId, String goalTitle, String kind, String progress, UUID threadPostId, boolean announce,
                  UUID itemId, String itemTitle, UUID by, Instant now, LocalDate clubDay) {
        boolean shared = "SHARED".equals(progress);
        var params = new MapSqlParameterSource("goal", goalId).addValue("item", itemId).addValue("by", by).addValue("at", Timestamp.from(now));
        if ("MILESTONES".equals(kind)) {
            UUID markFor = shared ? new UUID(0, 0) : by;                                   // shared: once for the club
            int marked = jdbc.update("insert into goals.milestone_marks (item_id, user_id, at) values (:item, :who, :at) on conflict do nothing",
                params.addValue("who", markFor));
            if (marked == 1) {
                events.publishEvent(new GoalMilestoneReached(clubId, goalId, goalTitle, threadPostId, itemId, itemTitle, by, shared, now));
            }
        }
        boolean finished = shared
            ? Boolean.TRUE.equals(jdbc.queryForObject("select bool_and(done_at is not null) from goals.items where goal_id = :goal", params, Boolean.class))
            : Boolean.TRUE.equals(jdbc.queryForObject("""
                select count(*) = (select count(*) from goals.items where goal_id = :goal) from goals.progress p
                join goals.items i on i.id = p.item_id where i.goal_id = :goal and p.user_id = :by""", params, Boolean.class));
        if (!finished) {
            return;
        }
        List<UUID> credited = shared
            ? jdbc.queryForList("select distinct done_by from goals.items where goal_id = :goal and done_by is not null", params, UUID.class)
            : List.of(by);
        LocalDate lastDue = jdbc.queryForObject("select max(due_on) from goals.items where goal_id = :goal", params, Date.class) instanceof Date d
            ? d.toLocalDate() : null;
        boolean anyNew = false;
        for (UUID person : credited) {
            int added = jdbc.update("insert into goals.finishes (goal_id, user_id, finished_at) values (:goal, :p, :at) on conflict do nothing",
                params.addValue("p", person));
            if (added == 0) {
                continue;
            }
            anyNew = true;
            int finishedHere = jdbc.queryForObject("""
                select count(*) from goals.finishes f join goals.goals g on g.id = f.goal_id where f.user_id = :p and g.club_id = :club""",
                params.addValue("club", clubId), Integer.class);
            award(person, clubId, "FIRST_FINISH", goalId, now);
            if (finishedHere >= FINISHER_GOALS) {
                award(person, clubId, "FINISHER", goalId, now);
            }
            if (lastDue != null && ChronoUnit.DAYS.between(clubDay, lastDue) >= EARLY_DAYS) {
                award(person, clubId, "EARLY_BIRD", goalId, now);
            }
            if (announce && !shared) {
                events.publishEvent(new GoalFinished(clubId, goalId, goalTitle, person, false, now));
            }
        }
        if (announce && shared && anyNew) {
            events.publishEvent(new GoalFinished(clubId, goalId, goalTitle, by, true, now));
        }
    }

    /** After a check-in: streak badges for the tiers reached. */
    void checkedIn(UUID clubId, UUID goalId, UUID person, int currentStreak, Instant now) {
        for (int tier : STREAK_TIERS) {
            if (currentStreak >= tier) {
                award(person, clubId, "STREAK_" + tier, goalId, now);
            }
        }
    }

    private void award(UUID person, UUID clubId, String kind, UUID goalId, Instant now) {
        jdbc.update("""
            insert into goals.badges (user_id, club_id, kind, earned_at, goal_id) values (:p, :club, :kind, :at, :goal)
            on conflict do nothing""",
            new MapSqlParameterSource("p", person).addValue("club", clubId).addValue("kind", kind).addValue("at", Timestamp.from(now))
                .addValue("goal", goalId));
    }

    static Set<String> kinds() {
        return Set.of("FIRST_FINISH", "FINISHER", "EARLY_BIRD", "STREAK_7", "STREAK_30", "STREAK_100");
    }
}
