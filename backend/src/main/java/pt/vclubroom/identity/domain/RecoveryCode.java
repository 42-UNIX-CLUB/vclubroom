package pt.vclubroom.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Persistable;

/**
 * A single-use code that stands in for the authenticator app (E23), shown once in a set of 10. Only its SHA-256 is
 * kept: 10 random characters from 32 (50 bits) are enough when the password is needed as well.
 */
@Entity
@Table(name = "two_factor_recovery_codes", schema = "identity")
public class RecoveryCode implements Persistable<UUID> {

    public static final int PER_SET = 10;
    private static final String ALPHABET = "abcdefghjkmnpqrstuvwxyz23456789";   // no 0/o, 1/l/i
    private static final SecureRandom RANDOM = new SecureRandom();

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "code_hash", nullable = false)
    private String codeHash;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @Transient
    private boolean isNew = true;

    protected RecoveryCode() {
    }

    public static RecoveryCode of(UUID userId, String rawCode, Instant now) {
        RecoveryCode c = new RecoveryCode();
        c.id = UUID.randomUUID();
        c.userId = userId;
        c.codeHash = hash(rawCode);
        c.createdAt = now;
        return c;
    }

    /** xxxxx-xxxxx */
    public static String newCode() {
        StringBuilder code = new StringBuilder(11);
        for (int i = 0; i < 10; i++) {
            if (i == 5) {
                code.append('-');
            }
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }

    /** Case, spaces and dashes don't matter when someone types one. */
    public static String hash(String rawCode) {
        String normal = rawCode == null ? "" : rawCode.toLowerCase(Locale.ROOT).replaceAll("[\\s-]", "");
        return PersonalAccessToken.hash(normal);
    }

    public void use(Instant now) {
        usedAt = now;
    }

    @Override
    public UUID getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }

    @PostLoad
    @PostPersist
    void markNotNew() { isNew = false; }

    public UUID userId() { return userId; }
    public Instant usedAt() { return usedAt; }
}
