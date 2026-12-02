package pt.vclubroom.identity.api;

import java.util.UUID;

/** Who blocked whom (E25-S01), for the modules that let people reach each other (direct messages, friend requests). */
public interface Blocks {

    /** True when by has blocked who. Blocks are one-way. */
    boolean hasBlocked(UUID by, UUID who);

    /** True when either has blocked the other: what direct messages and friend requests check. */
    boolean eitherBlocked(UUID a, UUID b);

    /** Everyone by has blocked: for counts that skip them, such as unread badges. */
    java.util.Set<UUID> blockedBy(UUID by);

    /** Everyone who has blocked who: their activity is hidden from who too (E30). */
    java.util.Set<UUID> blockersOf(UUID who);
}
