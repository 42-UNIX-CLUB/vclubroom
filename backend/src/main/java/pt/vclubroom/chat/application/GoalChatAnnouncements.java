package pt.vclubroom.chat.application;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import pt.vclubroom.goals.events.GoalFinished;

/** E36-S03: a finished goal, announced in the club's default chat channel as a system row. */
@Component
class GoalChatAnnouncements {

    static final String GOAL_FINISHED = "GOAL_FINISHED";

    private final ChatService chat;

    GoalChatAnnouncements(ChatService chat) {
        this.chat = chat;
    }

    @ApplicationModuleListener
    void on(GoalFinished e) {
        String body = e.shared() ? "ticked the last item: " + e.goalTitle() + " is done" : "finished " + e.goalTitle();
        UUID nonce = UUID.nameUUIDFromBytes(("goal-finished:" + e.goalId() + ":" + e.by()).getBytes(StandardCharsets.UTF_8));
        chat.announce(e.clubId(), e.by(), GOAL_FINISHED, body, nonce);
    }
}
