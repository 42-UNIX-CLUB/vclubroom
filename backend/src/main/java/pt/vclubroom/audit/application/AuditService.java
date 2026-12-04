package pt.vclubroom.audit.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.audit.api.AuditTrail;

/** The audit log (E35): written by AuditTrail in the action's transaction, read by Admin › Audit log, kept a year. */
@Service
public class AuditService implements AuditTrail {

    static final Duration KEPT = Duration.ofDays(365);
    static final int PAGE = 50;

    public record AuditPage(List<AuditEntry> items, Instant nextBefore) { }

    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper json;
    private final Clock clock;

    AuditService(NamedParameterJdbcTemplate jdbc, ObjectMapper json, Clock clock) {
        this.jdbc = jdbc;
        this.json = json;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void record(UUID actorId, String action, String targetType, String targetId, String label, Map<String, ?> details) {
        String data;
        try {
            data = json.writeValueAsString(details == null ? Map.of() : details);
        } catch (Exception e) {
            data = "{}";
        }
        jdbc.update("""
            insert into audit.entries (id, at, actor_id, action, target_type, target_id, target_label, details)
            values (:id, :at, :actor, :action, :type, :target, :label, cast(:details as jsonb))""",
            new MapSqlParameterSource("id", UUID.randomUUID()).addValue("at", Timestamp.from(clock.instant())).addValue("actor", actorId)
                .addValue("action", action).addValue("type", targetType).addValue("target", targetId)
                .addValue("label", label == null || label.length() <= 200 ? label : label.substring(0, 200)).addValue("details", data));
    }

    /** Newest first, 50 at a time; each filter only when given. */
    @Transactional(readOnly = true)
    public AuditPage page(String action, UUID actorId, Instant from, Instant to, Instant before) {
        return page(action, actorId, null, from, to, before);
    }

    /** U-21: target narrows to entries about one person (or anything else, by its id). */
    @Transactional(readOnly = true)
    public AuditPage page(String action, UUID actorId, String target, Instant from, Instant to, Instant before) {
        var params = new MapSqlParameterSource("limit", PAGE);
        StringBuilder where = new StringBuilder(" where true");
        if (action != null && !action.isBlank()) {
            where.append(" and action = :action");
            params.addValue("action", action);
        }
        if (actorId != null) {
            where.append(" and actor_id = :actor");
            params.addValue("actor", actorId);
        }
        if (target != null && !target.isBlank()) {
            where.append(" and target_id = :target");
            params.addValue("target", target.strip());
        }
        if (from != null) {
            where.append(" and at >= :from");
            params.addValue("from", Timestamp.from(from));
        }
        Instant until = before != null && (to == null || before.isBefore(to)) ? before : to;
        if (until != null) {
            where.append(" and at < :until");
            params.addValue("until", Timestamp.from(until));
        }
        var rows = jdbc.queryForList("select * from audit.entries" + where + " order by at desc, id limit :limit", params);
        List<AuditEntry> items = rows.stream().map(r -> new AuditEntry((UUID) r.get("id"), ((Timestamp) r.get("at")).toInstant(),
            (UUID) r.get("actor_id"), (String) r.get("action"), (String) r.get("target_type"), (String) r.get("target_id"),
            (String) r.get("target_label"), details(r.get("details")))).toList();
        return new AuditPage(items, items.size() == PAGE ? items.getLast().at() : null);
    }

    /** U-21: everyone who has done something in the log, for the admin filter (not only those on the loaded page). */
    @Transactional(readOnly = true)
    public List<UUID> actors() {
        return jdbc.queryForList("select distinct actor_id from audit.entries where actor_id is not null", Map.of(), UUID.class);
    }

    /** The action codes seen so far, for the filter. */
    @Transactional(readOnly = true)
    public List<String> actions() {
        return jdbc.queryForList("select distinct action from audit.entries order by action", Map.of(), String.class);
    }

    @Scheduled(cron = "${app.audit.prune-cron:0 37 4 * * *}")
    @Transactional
    public void prune() {
        jdbc.update("delete from audit.entries where at < :cutoff", new MapSqlParameterSource("cutoff", Timestamp.from(clock.instant().minus(KEPT))));
    }

    private Map<String, Object> details(Object value) {
        try {
            return value == null ? Map.of() : json.readValue(value.toString(), new TypeReference<Map<String, Object>>() { });
        } catch (Exception e) {
            return Map.of();
        }
    }
}
