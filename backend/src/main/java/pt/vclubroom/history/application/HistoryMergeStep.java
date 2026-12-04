package pt.vclubroom.history.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: club timeline entries by or about the person. */
@Component
class HistoryMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    HistoryMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        m.move("history.timeline_entries", "actor_id");
        m.move("history.timeline_entries", "subject_id");
        return List.of();
    }
}
