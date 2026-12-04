package pt.vclubroom.report.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: reports made (still anonymous to the reported), reports about the person, and decisions. */
@Component
class ReportMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    ReportMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        int made = m.moveDistinct("report.reports", "reporter_id", null, "target_type", "target_id");
        int about = m.move("report.reports", "target_author_id");
        about += jdbc.update("update report.reports set target_id = ? where target_type = 'USER' and target_id = ?",
            into.toString(), from.toString());
        m.move("report.reports", "decided_by");
        return List.of(MergeCount.of("REPORTS", made + about));
    }
}
