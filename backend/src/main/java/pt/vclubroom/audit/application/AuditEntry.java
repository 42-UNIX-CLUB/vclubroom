package pt.vclubroom.audit.application;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * One entry of the audit log, as Admin › Audit log shows it (E35-S02). actorId only: identity records into the log, so
 * the log can't ask identity for names (the page looks them up).
 */
public record AuditEntry(UUID id, Instant at, UUID actorId, String action, String targetType, String targetId,
                         String targetLabel, Map<String, Object> details) {
}
