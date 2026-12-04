package pt.vclubroom.emoji.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: emoji the merged-in account added. */
@Component
class EmojiMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    EmojiMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        new MergeSql(jdbc, from, into).move("emoji.emoji", "created_by");
        return List.of();
    }
}
