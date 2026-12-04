package pt.vclubroom.group.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: groups made and group memberships. */
@Component
class GroupMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    GroupMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        m.move("groups.groups", "created_by");
        m.moveDistinct("groups.group_members", "user_id", null, "group_id");
        m.move("groups.group_members", "added_by");
        return List.of();
    }
}
