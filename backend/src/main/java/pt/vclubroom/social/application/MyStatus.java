package pt.vclubroom.social.application;

import java.time.Instant;

/** What I chose (E32-S06): mode AUTO, BUSY or INVISIBLE, and a custom status that clears at expiresAt (null: never). */
public record MyStatus(String mode, String text, String emoji, Instant expiresAt) {
}
