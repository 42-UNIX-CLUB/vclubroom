package pt.vclubroom.social.application;

import java.time.Instant;

/** What I chose (E32-S06): mode AUTO, BUSY or INVISIBLE, and a custom status that clears at expiresAt (null: never). */
/**
 * My chosen status. busyUntil (U-18): when Busy ends by itself, null = until turned off. duration is only read on a
 * change: UNTIL_4AM (the next 04:00 Lisbon, the default), 1H, 4H or UNTIL_TURNED_OFF.
 */
public record MyStatus(String mode, String text, String emoji, Instant expiresAt, Instant busyUntil, String duration) {

    public MyStatus(String mode, String text, String emoji, Instant expiresAt) {
        this(mode, text, emoji, expiresAt, null, null);
    }
}
