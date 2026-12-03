package pt.vclubroom.goals.web;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.goals.application.GoalService;
import pt.vclubroom.goals.application.GoalViews.GoalChange;
import pt.vclubroom.goals.application.GoalViews.GoalView;
import pt.vclubroom.goals.application.GoalViews.NewGoal;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** Club goals (E36-S01). In the clubs area for tokens (ApiScopes). */
@RestController
class GoalController {

    private final GoalService goals;

    GoalController(GoalService goals) {
        this.goals = goals;
    }

    @GetMapping("/api/clubs/{clubId}/goals")
    List<GoalView> clubGoals(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("clubId") UUID clubId,
                             @RequestParam(name = "archived", defaultValue = "false") boolean archived) {
        return goals.ofClub(me.actor(), clubId, archived);
    }

    @PostMapping("/api/clubs/{clubId}/goals")
    @ResponseStatus(HttpStatus.CREATED)
    GoalView createGoal(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("clubId") UUID clubId, @RequestBody NewGoal request) {
        return goals.create(me.actor(), clubId, request);
    }

    @GetMapping("/api/goals/{goalId}")
    GoalView goal(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("goalId") UUID goalId) {
        return goals.get(me.actor(), goalId);
    }

    @PatchMapping("/api/goals/{goalId}")
    GoalView changeGoal(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("goalId") UUID goalId, @RequestBody GoalChange change) {
        return goals.change(me.actor(), goalId, change);
    }

    @DeleteMapping("/api/goals/{goalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteGoal(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("goalId") UUID goalId) {
        goals.delete(me.actor(), goalId);
    }

    /** E36-S03: a challenge's opt-in leaderboard: top 5 plus me. */
    @GetMapping("/api/goals/{goalId}/leaderboard")
    pt.vclubroom.goals.application.GoalViews.Leaderboard leaderboard(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("goalId") UUID goalId) {
        return goals.leaderboard(me.actor(), goalId);
    }

    /** E36-S03: hide myself from a challenge's leaderboard (PUT), or show myself again (DELETE). */
    @PutMapping("/api/goals/{goalId}/leaderboard/hidden")
    pt.vclubroom.goals.application.GoalViews.Leaderboard hide(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("goalId") UUID goalId) {
        return goals.hideFromLeaderboard(me.actor(), goalId, true);
    }

    @DeleteMapping("/api/goals/{goalId}/leaderboard/hidden")
    pt.vclubroom.goals.application.GoalViews.Leaderboard show(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("goalId") UUID goalId) {
        return goals.hideFromLeaderboard(me.actor(), goalId, false);
    }

    /** E36-S02: check in to a challenge for the current club day or week, or undo it. */
    @PutMapping("/api/goals/{goalId}/checkin")
    GoalView checkIn(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("goalId") UUID goalId) {
        return goals.checkIn(me.actor(), goalId, true);
    }

    @DeleteMapping("/api/goals/{goalId}/checkin")
    GoalView undoCheckIn(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("goalId") UUID goalId) {
        return goals.checkIn(me.actor(), goalId, false);
    }

    @PutMapping("/api/goals/{goalId}/join")
    GoalView joinGoal(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("goalId") UUID goalId) {
        return goals.join(me.actor(), goalId, true);
    }

    @DeleteMapping("/api/goals/{goalId}/join")
    GoalView leaveGoal(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("goalId") UUID goalId) {
        return goals.join(me.actor(), goalId, false);
    }

    @PutMapping("/api/goal-items/{itemId}/done")
    GoalView tickGoalItem(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("itemId") UUID itemId) {
        return goals.tick(me.actor(), itemId, true);
    }

    @DeleteMapping("/api/goal-items/{itemId}/done")
    GoalView untickGoalItem(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("itemId") UUID itemId) {
        return goals.tick(me.actor(), itemId, false);
    }
}
