package pt.vclubroom.support.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: support tickets. */
@Component
class SupportMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    SupportMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        return List.of(MergeCount.of("TICKETS", m.move("support.tickets", "reporter_id")));
    }
}
