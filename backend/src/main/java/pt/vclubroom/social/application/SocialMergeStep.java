package pt.vclubroom.social.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/**
 * E37-S04: friends and follows are unions (a friendship or follow between the two accounts goes), friend requests
 * follow, activity moves; status, profile look and settings stay the account that stays's own.
 */
@Component
class SocialMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    SocialMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        jdbc.update("delete from social.friendships where user_a = least(?::uuid, ?::uuid) and user_b = greatest(?::uuid, ?::uuid)",
            from, into, from, into);
        int friends = jdbc.update("""
            insert into social.friendships (user_a, user_b, since)
            select least(?::uuid, other), greatest(?::uuid, other), since from (
                select case when user_a = ? then user_b else user_a end as other, since
                from social.friendships where user_a = ? or user_b = ?) f
            on conflict (user_a, user_b) do update set since = least(social.friendships.since, excluded.since)""",
            into, into, from, from, from);
        jdbc.update("delete from social.friendships where user_a = ? or user_b = ?", from, from);
        m.movePair("social.friend_requests", "sender_id", "recipient_id");
        int follows = m.movePair("social.follows", "follower_id", "followee_id");
        m.move("social.activities", "actor_id");
        m.moveDistinct("social.settings", "user_id", null);
        m.moveDistinct("social.statuses", "user_id", null);
        m.moveDistinct("social.profile_looks", "user_id", null);
        return List.of(MergeCount.of("FRIENDS", friends), MergeCount.of("FOLLOWS", follows));
    }
}
