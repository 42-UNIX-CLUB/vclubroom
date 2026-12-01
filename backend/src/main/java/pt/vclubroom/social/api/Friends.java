package pt.vclubroom.social.api;

import java.util.UUID;

/** How other modules ask about friendships (E26-S01): direct messages are friends-only by default. */
public interface Friends {

    boolean areFriends(UUID a, UUID b);
}
