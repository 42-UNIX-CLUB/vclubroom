package pt.vclubroom.goals.application;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import pt.vclubroom.membership.events.MemberLeft;

/**
 * Someone who left a club, or was removed from it, leaves its goals as if they had pressed Leave: their joins, ticks and
 * check-ins go, so the goals stop showing in their calendar, Today strip and reminders, and they leave joiner counts and
 * leaderboards. Shared items they ticked stay ticked. Idempotent.
 */
@Component
class GoalsMemberLeftListener {

    private final NamedParameterJdbcTemplate jdbc;

    GoalsMemberLeftListener(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @ApplicationModuleListener
    void on(MemberLeft left) {
        var params = new MapSqlParameterSource("club", left.clubId()).addValue("user", left.userId());
        jdbc.update("""
            delete from goals.progress where user_id = :user
              and item_id in (select i.id from goals.items i join goals.goals g on g.id = i.goal_id where g.club_id = :club)""", params);
        jdbc.update("delete from goals.checkins where user_id = :user and goal_id in (select id from goals.goals where club_id = :club)", params);
        jdbc.update("delete from goals.joins where user_id = :user and goal_id in (select id from goals.goals where club_id = :club)", params);
    }
}
