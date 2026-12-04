package pt.vclubroom.club.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: clubs founded, reviews made and revival requests. */
@Component
class ClubMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    ClubMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        m.move("club.clubs", "founder_id");
        m.move("club.clubs", "reviewed_by");
        m.moveDistinct("club.revival_requests", "requester_id", "{t}.status = 'PENDING'", "club_id");
        m.move("club.revival_requests", "requester_id");
        m.move("club.revival_requests", "reviewed_by");
        return List.of();
    }
}
