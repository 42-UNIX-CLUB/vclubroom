package pt.vclubroom.membership.application;

import java.time.Instant;
import java.util.UUID;

/**
 * What /invite/<token> shows a signed-in person (E07-S05): the club, and whether the link works. state: ACTIVE,
 * EXPIRED, USED_UP, REVOKED or CLUB_NOT_ACTIVE.
 */
public record InviteLinkPreview(UUID clubId, String clubSlug, String clubName, String state, Instant expiresAt,
                                boolean alreadyMember) {
}
