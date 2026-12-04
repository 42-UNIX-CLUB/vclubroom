package pt.vclubroom.media.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: uploads. */
@Component
class MediaMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    MediaMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        return List.of(MergeCount.of("MEDIA", m.move("media.media_objects", "owner_id")));
    }
}
