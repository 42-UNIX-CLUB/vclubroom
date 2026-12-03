package pt.vclubroom.club.spi;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

/**
 * Which clubs have an owner (E34-S06: orphaned clubs in the admins' "Needs you"). Owners live in the membership
 * module, which implements this; club never references membership.
 */
public interface ClubOwnerDirectory {

    /** The subset of these clubs with at least one active owner. */
    Set<UUID> withOwner(Collection<UUID> clubIds);
}
