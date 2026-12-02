package pt.vclubroom.social.application;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.calendar.events.EventScheduled;
import pt.vclubroom.club.events.ClubApproved;
import pt.vclubroom.forum.events.PostPublished;
import pt.vclubroom.membership.events.MemberJoined;

/**
 * The activity log behind the feed (E30-S01): a row per join, post, event and new club, from the events the other
 * modules publish. Who sees a row is decided when the feed is read. A redelivered event records nothing new.
 */
@Component
public class ActivityRecorder {

    static final Duration KEPT = Duration.ofDays(90);

    private final JdbcTemplate jdbc;
    private final Clock clock;

    ActivityRecorder(JdbcTemplate jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    /** Founding a club is its NEW_CLUB activity, not a join. */
    @ApplicationModuleListener
    void on(MemberJoined e) {
        if (!"FOUNDED".equals(e.via())) {
            record("JOINED_CLUB", e.userId(), e.clubId(), null, e.membershipId(), null, null, e.occurredAt());
        }
    }

    @ApplicationModuleListener
    void on(PostPublished e) {
        record("POSTED", e.authorId(), e.clubId(), e.spaceId(), e.postId(), e.title(), e.excerpt(), e.occurredAt());
    }

    @ApplicationModuleListener
    void on(EventScheduled e) {
        record("SCHEDULED_EVENT", e.createdBy(), e.clubId(), e.spaceId(), e.eventId(), e.title(), null, e.occurredAt());
    }

    @ApplicationModuleListener
    void on(ClubApproved e) {
        record("NEW_CLUB", e.founderId(), e.clubId(), null, e.clubId(), e.name(), null, e.occurredAt());
    }

    /** Daily: the feed only goes back so far. Harmless on every backend instance. */
    @Scheduled(cron = "${app.social.activity-prune-cron:0 17 4 * * *}")
    @Transactional
    public void prune() {
        jdbc.update("delete from social.activities where at < ?", Timestamp.from(clock.instant().minus(KEPT)));
    }

    private void record(String kind, UUID actorId, UUID clubId, UUID spaceId, UUID targetId, String title, String excerpt, Instant at) {
        if (actorId == null || clubId == null || targetId == null) {
            return;
        }
        jdbc.update("""
            insert into social.activities (id, kind, actor_id, club_id, space_id, target_id, title, excerpt, at)
            values (?, ?, ?, ?, ?, ?, ?, ?, ?) on conflict (kind, target_id) do nothing""",
            UUID.randomUUID(), kind, actorId, clubId, spaceId, targetId, clip(title, 200), clip(excerpt, 300),
            Timestamp.from(at == null ? clock.instant() : at));
    }

    private static String clip(String text, int max) {
        return text == null || text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }
}
