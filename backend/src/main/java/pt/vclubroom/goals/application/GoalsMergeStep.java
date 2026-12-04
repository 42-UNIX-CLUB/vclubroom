package pt.vclubroom.goals.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: goals made, joined and ticked off, check-ins, finishes and badges (one of each kind per club). */
@Component
class GoalsMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    GoalsMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        m.move("goals.goals", "created_by");
        m.move("goals.items", "done_by");
        int goals = m.moveDistinct("goals.joins", "user_id", null, "goal_id");
        m.moveDistinct("goals.progress", "user_id", null, "item_id");
        m.moveDistinct("goals.checkins", "user_id", null, "goal_id", "period");
        m.moveDistinct("goals.finishes", "user_id", null, "goal_id");
        m.moveDistinct("goals.milestone_marks", "user_id", null, "item_id");
        int badges = m.moveDistinct("goals.badges", "user_id", null, "club_id", "kind");
        m.moveDistinct("goals.badge_settings", "user_id", null);
        return List.of(MergeCount.of("GOALS", goals), MergeCount.of("BADGES", badges));
    }
}
