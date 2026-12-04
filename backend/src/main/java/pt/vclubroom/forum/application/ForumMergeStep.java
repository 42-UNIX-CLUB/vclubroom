package pt.vclubroom.forum.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: posts, comments, reactions and read positions. */
@Component
class ForumMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    ForumMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        int posts = m.move("forum.posts", "author_id");
        m.move("forum.posts", "deleted_by");
        int comments = m.move("forum.comments", "author_id");
        m.move("forum.comments", "deleted_by");
        m.moveDistinct("forum.reactions", "user_id", null, "target_type", "target_id", "emoji");
        m.moveDistinct("forum.read_positions", "user_id", null, "channel_id");
        return List.of(MergeCount.of("POSTS", posts), MergeCount.of("COMMENTS", comments));
    }
}
