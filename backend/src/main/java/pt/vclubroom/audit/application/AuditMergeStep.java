package pt.vclubroom.audit.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: entries by the merged-in account, and about it, now belong to the account that stays (U-21). */
@Component
class AuditMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    AuditMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        int entries = m.move("audit.entries", "actor_id");
        entries += jdbc.update("update audit.entries set target_id = ? where target_type = 'USER' and target_id = ?",
            into.toString(), from.toString());
        return List.of(MergeCount.of("AUDIT_ENTRIES", entries));
    }
}
