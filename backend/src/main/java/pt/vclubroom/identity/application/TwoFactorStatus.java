package pt.vclubroom.identity.application;

import java.time.Instant;

/** Settings › Security (E23): whether the second factor is on, since when, and how many recovery codes are left. */
public record TwoFactorStatus(boolean available, boolean enabled, Instant enabledAt, int recoveryCodesLeft) {
}
