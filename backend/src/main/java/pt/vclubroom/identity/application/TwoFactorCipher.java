package pt.vclubroom.identity.application;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.stereotype.Component;
import pt.vclubroom.shared.error.UnavailableException;

/**
 * Encrypts TOTP secrets at rest (E23) with AES-256-GCM. The key is app.two-factor.key (APP_TWO_FACTOR_KEY: 32 random
 * bytes in base64, `openssl rand -base64 32`). The user's id is bound in as associated data, so a secret copied onto
 * another account doesn't decrypt. Without a key, the backend still starts, and the second factor is unavailable.
 */
@Component
class TwoFactorCipher {

    private static final Logger log = LoggerFactory.getLogger(TwoFactorCipher.class);
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final SecureRandom RANDOM = new SecureRandom();

    /** requiredForAdmins (E23-S03): on unless switched off; it only applies when a key is set. */
    @ConfigurationProperties("app.two-factor")
    record Properties(String key, @DefaultValue("true") boolean requiredForAdmins) {
    }

    private final SecretKey key;
    private final boolean requiredForAdmins;

    TwoFactorCipher(Properties properties) {
        this.key = parse(properties.key());
        this.requiredForAdmins = properties.requiredForAdmins();
        if (key == null) {
            log.warn("APP_TWO_FACTOR_KEY is not set: the second factor (authenticator apps) is unavailable");
        }
    }

    boolean available() {
        return key != null;
    }

    /** Administrators must have a second factor: never without a key, since nobody could set one up. */
    boolean requiredForAdmins() {
        return key != null && requiredForAdmins;
    }

    byte[] encrypt(UUID userId, byte[] plain) {
        try {
            byte[] nonce = new byte[NONCE_BYTES];
            RANDOM.nextBytes(nonce);
            Cipher cipher = cipher(Cipher.ENCRYPT_MODE, nonce, userId);
            byte[] sealed = cipher.doFinal(plain);
            return ByteBuffer.allocate(NONCE_BYTES + sealed.length).put(nonce).put(sealed).array();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Couldn't encrypt a two-factor secret", e);
        }
    }

    byte[] decrypt(UUID userId, byte[] stored) {
        try {
            ByteBuffer in = ByteBuffer.wrap(stored);
            byte[] nonce = new byte[NONCE_BYTES];
            in.get(nonce);
            byte[] sealed = new byte[in.remaining()];
            in.get(sealed);
            return cipher(Cipher.DECRYPT_MODE, nonce, userId).doFinal(sealed);
        } catch (GeneralSecurityException e) {
            // A changed APP_TWO_FACTOR_KEY, or a damaged row: the person can't use their app until an admin resets it.
            throw new IllegalStateException("Couldn't decrypt a two-factor secret: was APP_TWO_FACTOR_KEY changed?", e);
        }
    }

    private Cipher cipher(int mode, byte[] nonce, UUID userId) throws GeneralSecurityException {
        if (key == null) {
            throw new Unavailable();
        }
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, key, new GCMParameterSpec(TAG_BITS, nonce));
        cipher.updateAAD(userId.toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        return cipher;
    }

    private static SecretKey parse(String base64) {
        if (base64 == null || base64.isBlank()) {
            return null;
        }
        byte[] bytes = Base64.getDecoder().decode(base64.trim());
        if (bytes.length != 32) {
            throw new IllegalArgumentException("APP_TWO_FACTOR_KEY must be 32 bytes in base64 (openssl rand -base64 32)");
        }
        return new SecretKeySpec(bytes, "AES");
    }

    /** 503: the server isn't configured for it, nothing the person can fix. */
    static class Unavailable extends UnavailableException {
        Unavailable() {
            super("TWO_FACTOR_UNAVAILABLE", "Two-factor sign-in isn't available on this server yet.");
        }
    }
}
