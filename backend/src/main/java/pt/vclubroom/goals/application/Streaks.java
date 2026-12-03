package pt.vclubroom.goals.application;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Kind streaks (E36-S02, UX review): a period is a club day (daily) or a club week starting on Monday (weekly). For daily
 * challenges, one missed day in any 7 is forgiven (a "duck nap"); the current period, still open, never breaks a
 * streak. "Longest" is kept so a broken streak still shows progress.
 */
public final class Streaks {

    public enum Mark { DONE, NAPPED, MISSED, OPEN }

    public record Day(LocalDate period, Mark mark) { }

    public record Summary(int current, int longest, List<Day> recent) { }

    private Streaks() {
    }

    public static LocalDate periodOf(LocalDate clubDay, String cadence) {
        return "WEEKLY".equals(cadence) ? clubDay.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) : clubDay;
    }

    static LocalDate previous(LocalDate period, String cadence) {
        return "WEEKLY".equals(cadence) ? period.minusWeeks(1) : period.minusDays(1);
    }

    static LocalDate next(LocalDate period, String cadence) {
        return "WEEKLY".equals(cadence) ? period.plusWeeks(1) : period.plusDays(1);
    }

    /** checkins: the periods done; today: the current club day; recentCount: how many periods the row shows. */
    public static Summary summarize(Set<LocalDate> checkins, LocalDate today, String cadence, int recentCount) {
        LocalDate now = periodOf(today, cadence);
        boolean daily = !"WEEKLY".equals(cadence);
        // Marks from the first check-in to now, with naps where forgiven.
        List<Day> marks = new ArrayList<>();
        LocalDate first = checkins.stream().min(LocalDate::compareTo).orElse(now);
        LocalDate lastNap = null;
        int run = 0;
        int longest = 0;
        for (LocalDate p = first; !p.isAfter(now); p = next(p, cadence)) {
            Mark mark;
            if (checkins.contains(p)) {
                mark = Mark.DONE;
                run++;
            } else if (p.equals(now)) {
                mark = Mark.OPEN;                                   // today can still be checked in
            } else if (daily && run > 0 && (lastNap == null || !lastNap.plusDays(7).isAfter(p))) {
                mark = Mark.NAPPED;
                lastNap = p;
            } else {
                mark = Mark.MISSED;
                run = 0;
            }
            longest = Math.max(longest, run);
            marks.add(new Day(p, mark));
        }
        List<Day> recent = new ArrayList<>();
        for (LocalDate p = now; recent.size() < recentCount; p = previous(p, cadence)) {
            LocalDate period = p;
            recent.addFirst(marks.stream().filter(d -> d.period().equals(period)).findFirst()
                .orElse(new Day(period, period.equals(now) ? Mark.OPEN : Mark.MISSED)));
        }
        return new Summary(run, longest, recent);
    }
}
