package pt.vclubroom.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Persistable;

/**
 * Someone's authenticator app (E23): the TOTP secret, encrypted (TwoFactorCipher), and the state around it. It counts
 * as on once a first code has confirmed it. Five wrong codes in a row lock code checks for 15 minutes.
 */
@Entity
@Table(name = "two_factor", schema = "identity")
public class TwoFactor implements Persistable<UUID> {

    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final Duration LOCK = Duration.ofMinutes(15);

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(nullable = false)
    private byte[] secret;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    @Column(name = "last_used_step", nullable = false)
    private long lastUsedStep;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Transient
    private boolean isNew = true;

    protected TwoFactor() {
    }

    /** Set up, not yet confirmed: encryptedSecret comes from TwoFactorCipher. */
    public static TwoFactor start(UUID userId, byte[] encryptedSecret, Instant now) {
        TwoFactor t = new TwoFactor();
        t.userId = userId;
        t.secret = encryptedSecret;
        t.createdAt = now;
        return t;
    }

    /** A new secret for a setup that wasn't confirmed: the app is scanned again. */
    public void restart(byte[] encryptedSecret, Instant now) {
        if (isOn()) {
            throw new IllegalStateException("already on");
        }
        secret = encryptedSecret;
        createdAt = now;
        lastUsedStep = 0;
        failedAttempts = 0;
        lockedUntil = null;
    }

    public boolean isOn() {
        return confirmedAt != null;
    }

    public boolean lockedAt(Instant now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }

    /** A right code for this step: later codes must be for later steps, and the wrong-code count starts again. */
    public void accept(long step, Instant now) {
        lastUsedStep = step;
        failedAttempts = 0;
        lockedUntil = null;
        if (confirmedAt == null) {
            confirmedAt = now;
        }
    }

    /** A recovery code was used: it resets the count like a right code. */
    public void acceptRecoveryCode() {
        failedAttempts = 0;
        lockedUntil = null;
    }

    /** A wrong code. True when this one locked the checks. */
    public boolean reject(Instant now) {
        failedAttempts++;
        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            failedAttempts = 0;
            lockedUntil = now.plus(LOCK);
            return true;
        }
        return false;
    }

    @Override
    public UUID getId() { return userId; }

    @Override
    public boolean isNew() { return isNew; }

    @PostLoad
    @PostPersist
    void markNotNew() { isNew = false; }

    public UUID userId() { return userId; }
    public byte[] secret() { return secret.clone(); }
    public Instant confirmedAt() { return confirmedAt; }
    public long lastUsedStep() { return lastUsedStep; }
    public Instant lockedUntil() { return lockedUntil; }
}
