package pt.vclubroom.social.application;

import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import pt.vclubroom.identity.events.UserBlocked;

/** Blocking someone ends the friendship and removes waiting requests both ways, silently (E26-S01). */
@Component
class BlockListener {

    private final FriendService friends;

    BlockListener(FriendService friends) {
        this.friends = friends;
    }

    @ApplicationModuleListener
    void on(UserBlocked e) {
        friends.separate(e.blockerId(), e.blockedId());
    }
}
