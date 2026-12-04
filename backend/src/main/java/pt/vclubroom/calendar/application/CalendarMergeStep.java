package pt.vclubroom.calendar.application;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.merge.AccountMergeStep;
import pt.vclubroom.shared.merge.MergeCount;
import pt.vclubroom.shared.merge.MergeSql;

/** E37-S04: events made, RSVPs (one per event: the account that stays keeps its own) and the calendar feed. */
@Component
class CalendarMergeStep implements AccountMergeStep {

    private final JdbcTemplate jdbc;

    CalendarMergeStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MergeCount> merge(UUID from, UUID into) {
        MergeSql m = new MergeSql(jdbc, from, into);
        m.move("calendar.events", "created_by");
        int rsvps = m.moveDistinct("calendar.rsvps", "user_id", null, "event_id");
        m.moveDistinct("calendar.feed_tokens", "user_id", null);
        return List.of(MergeCount.of("EVENT_RSVPS", rsvps));
    }
}
