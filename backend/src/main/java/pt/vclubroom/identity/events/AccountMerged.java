package pt.vclubroom.identity.events;

import java.time.Instant;
import java.util.UUID;

/**
 * E37-S04: an admin merged {@code mergedId} (closed now) into {@code keptId}. The closed account's address is told too,
 * when it has its own ({@code tellClosed}).
 */
public record AccountMerged(UUID keptId, String keptLogin, UUID mergedId, String mergedLogin, boolean tellClosed, Instant at) {
}
