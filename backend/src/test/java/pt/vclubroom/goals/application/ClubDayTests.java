package pt.vclubroom.goals.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/** U-04: a club day ends at 04:00 Lisbon. */
class ClubDayTests {

    private static LocalDate at(String instant) {
        return ClubDay.today(Clock.fixed(Instant.parse(instant), ZoneOffset.UTC));
    }

    @Test
    void oneInTheMorningIsStillTheEveningBefore() {
        assertThat(at("2026-12-11T01:00:00Z")).isEqualTo(LocalDate.of(2026, 12, 10));     // Lisbon is UTC in winter
        assertThat(at("2026-12-11T03:59:00Z")).isEqualTo(LocalDate.of(2026, 12, 10));
        assertThat(at("2026-12-11T04:00:00Z")).isEqualTo(LocalDate.of(2026, 12, 11));
        assertThat(at("2026-07-11T02:30:00Z")).isEqualTo(LocalDate.of(2026, 7, 10));      // summer (UTC+1): 03:30 Lisbon
        assertThat(at("2026-07-11T03:00:00Z")).isEqualTo(LocalDate.of(2026, 7, 11));      // 04:00 Lisbon
    }
}
