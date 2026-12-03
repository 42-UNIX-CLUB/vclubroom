package pt.vclubroom.audit.api;

import java.util.Map;
import java.util.UUID;

/**
 * Records an admin action (E35-S01), in the caller's transaction: if the action rolls back, so does its entry.
 * action: a code such as CLUB_APPROVED; targetType: CLUB, USER, CAMPUS_GROUP, COMMUNITY_TOPIC, COMMUNITY_POST,
 * ROOM_MESSAGE or REPORT; label: something readable about the target at that moment (a name, a login), or null.
 */
public interface AuditTrail {

    void record(UUID actorId, String action, String targetType, String targetId, String label, Map<String, ?> details);

    default void record(UUID actorId, String action, String targetType, Object targetId, String label) {
        record(actorId, action, targetType, String.valueOf(targetId), label, Map.of());
    }
}
