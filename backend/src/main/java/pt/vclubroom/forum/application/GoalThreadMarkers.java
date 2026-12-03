package pt.vclubroom.forum.application;

import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import pt.vclubroom.goals.events.GoalMilestoneReached;

/** E36-S03: a goal's milestone, marked in its linked discussion thread as a system row ("Ana finished Chapters 1–5"). */
@Component
class GoalThreadMarkers {

    static final String MILESTONE = "GOAL_MILESTONE";

    private final CommentService comments;

    GoalThreadMarkers(CommentService comments) {
        this.comments = comments;
    }

    @ApplicationModuleListener
    void on(GoalMilestoneReached e) {
        if (e.threadPostId() == null) {
            return;
        }
        comments.addSystemComment(e.threadPostId(), e.by(), MILESTONE,
            e.shared() ? "ticked " + e.itemTitle() + " for the club" : "finished " + e.itemTitle());
    }
}
