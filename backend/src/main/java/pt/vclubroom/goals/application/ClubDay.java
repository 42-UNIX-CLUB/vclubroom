package pt.vclubroom.goals.application;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * The club day (U-04, owner's decision of 2026-12-03): a day ends at 04:00 Europe/Lisbon, because 42 runs late, so
 * 01:00 still counts as the evening before. Used for "Ended", "due" and (E36-S02) challenge check-ins.
 */
public final class ClubDay {

    static final ZoneId LISBON = ZoneId.of("Europe/Lisbon");
    static final int ENDS_AT_HOUR = 4;

    private ClubDay() {
    }

    public static LocalDate today(Clock clock) {
        return LocalDateTime.now(clock.withZone(LISBON)).minusHours(ENDS_AT_HOUR).toLocalDate();
    }
}
