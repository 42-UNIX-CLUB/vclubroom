package pt.vclubroom.goals.web;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.goals.application.GoalCalendar;
import pt.vclubroom.goals.application.GoalCalendar.Deadline;
import pt.vclubroom.goals.application.GoalCalendar.TodayEntry;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** Goals across time (E36-S02): deadlines for the club and personal calendars, and my Today strip. */
@RestController
class GoalCalendarController {

    private final GoalCalendar calendar;

    GoalCalendarController(GoalCalendar calendar) {
        this.calendar = calendar;
    }

    @GetMapping("/api/clubs/{clubId}/goal-deadlines")
    List<Deadline> clubGoalDeadlines(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("clubId") UUID clubId,
                                     @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                     @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return calendar.ofClub(me.actor(), clubId, from, to);
    }

    @GetMapping("/api/me/goal-deadlines")
    List<Deadline> myGoalDeadlines(@AuthenticationPrincipal AuthenticatedUser me,
                                   @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                   @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return calendar.mine(me.userId(), from, to);
    }

    @GetMapping("/api/me/goals/today")
    List<TodayEntry> myGoalsToday(@AuthenticationPrincipal AuthenticatedUser me) {
        return calendar.today(me.userId());
    }
}
