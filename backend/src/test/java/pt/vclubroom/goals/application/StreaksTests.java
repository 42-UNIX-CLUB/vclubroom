package pt.vclubroom.goals.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;
import pt.vclubroom.goals.application.Streaks.Mark;

/** E36-S02: kind streaks. */
class StreaksTests {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    private static LocalDate d(int day) {
        return LocalDate.of(2026, 12, day);
    }

    @Test
    void todayStillOpenDoesNotBreakTheStreak() {
        var s = Streaks.summarize(Set.of(d(17), d(18), d(19)), TODAY, "DAILY", 14);
        assertThat(s.current()).isEqualTo(3);
        assertThat(s.recent().getLast().mark()).isEqualTo(Mark.OPEN);
    }

    @Test
    void oneMissedDayInSevenIsANap() {
        var s = Streaks.summarize(Set.of(d(15), d(16), d(18), d(19), d(20)), TODAY, "DAILY", 14);
        assertThat(s.current()).isEqualTo(5);                        // the 17th napped
        assertThat(s.recent().stream().filter(x -> x.period().equals(d(17))).findFirst().orElseThrow().mark()).isEqualTo(Mark.NAPPED);
    }

    @Test
    void twoMissesInAWeekBreakItButLongestRemains() {
        var s = Streaks.summarize(Set.of(d(10), d(11), d(12), d(13), d(15), d(17), d(18), d(19)), TODAY, "DAILY", 14);
        // 14th napped (the run reaches 5 on the 15th); 16th missed: a second miss within 7 days breaks it. 17–19: 3.
        assertThat(s.longest()).isEqualTo(5);
        assertThat(s.current()).isEqualTo(3);
    }

    @Test
    void weeklyCountsWeeksFromMonday() {
        assertThat(Streaks.periodOf(d(20), "WEEKLY")).isEqualTo(d(14));          // Sunday the 20th → Monday the 14th
        var s = Streaks.summarize(Set.of(d(7), d(14)), TODAY, "WEEKLY", 8);
        assertThat(s.current()).isEqualTo(2);
        assertThat(s.recent()).hasSize(8);
    }
}
