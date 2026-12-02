package pt.vclubroom.space.api;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import pt.vclubroom.shared.security.Actor;

/** The single source of truth for content access: forum, chat and calendar ask here and never evaluate rules. */
public interface SpaceAccessPolicy {

    /** @throws pt.vclubroom.shared.error.NotFoundException CHANNEL_NOT_FOUND */
    ChannelAccess forChannel(UUID channelId, Actor actor);

    /**
     * Whether the channel exists, without throwing: for callers that must tell "gone" from "not readable" inside their
     * own transaction (a NotFoundException from forChannel would mark it rollback-only).
     */
    boolean channelExists(UUID channelId);

    /** @throws pt.vclubroom.shared.error.NotFoundException SPACE_NOT_FOUND */
    SpaceAccess forSpace(UUID spaceId, Actor actor);

    /** Batch read filter (campus calendar, club feed): returns the subset the actor can read. */
    Set<UUID> filterReadableSpaces(Actor actor, Collection<UUID> spaceIds);

    /** The channels of one type in a club that the actor can read. */
    Set<UUID> readableChannels(UUID clubId, Actor actor, ChannelType type);

    /** Forum channels of a club the actor can read (club feed). */
    Set<UUID> readableForumChannels(UUID clubId, Actor actor);
}
