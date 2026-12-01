package pt.vclubroom.social.application;

import java.util.UUID;

/**
 * Where I stand with someone (E26-S01): NONE, REQUESTED (I asked), RECEIVED (they asked and I haven't declined) or
 * FRIENDS. requestId is set for REQUESTED and RECEIVED.
 */
public record FriendshipView(String status, UUID requestId) {

    static final FriendshipView NONE = new FriendshipView("NONE", null);
    static final FriendshipView FRIENDS = new FriendshipView("FRIENDS", null);
}
