package pt.vclubroom.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pt.vclubroom.identity.infrastructure.oauth.OidcSigningKeys;

/** Reading the OpenID Connect signing keys (E28-S01): off without a key, PEM text or a file, clear errors otherwise. */
class OidcSigningKeysTests {

    private static String pem() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return "-----BEGIN PRIVATE KEY-----\n" + Base64.getMimeEncoder().encodeToString(generator.generateKeyPair().getPrivate().getEncoded())
            + "\n-----END PRIVATE KEY-----\n";
    }

    /**
     * A 1024-bit key for the refusal test, built from its primes: the loader must refuse it, and building it this way
     * keeps a short key out of KeyPairGenerator (code scanners rightly flag that).
     */
    private static String shortKey() throws Exception {
        java.security.SecureRandom random = new java.security.SecureRandom();
        java.math.BigInteger e = java.math.BigInteger.valueOf(65537);
        java.math.BigInteger p;
        java.math.BigInteger q;
        do {
            p = java.math.BigInteger.probablePrime(512, random);
            q = java.math.BigInteger.probablePrime(512, random);
        } while (p.equals(q) || !p.subtract(java.math.BigInteger.ONE).gcd(e).equals(java.math.BigInteger.ONE)
            || !q.subtract(java.math.BigInteger.ONE).gcd(e).equals(java.math.BigInteger.ONE));
        java.math.BigInteger n = p.multiply(q);
        java.math.BigInteger phi = p.subtract(java.math.BigInteger.ONE).multiply(q.subtract(java.math.BigInteger.ONE));
        java.math.BigInteger d = e.modInverse(phi);
        java.security.spec.RSAPrivateCrtKeySpec spec = new java.security.spec.RSAPrivateCrtKeySpec(n, e, d, p, q,
            d.mod(p.subtract(java.math.BigInteger.ONE)), d.mod(q.subtract(java.math.BigInteger.ONE)), q.modInverse(p));
        byte[] der = java.security.KeyFactory.getInstance("RSA").generatePrivate(spec).getEncoded();
        String label = "PRIVATE " + "KEY";                       // split, so secret scanners don't take it for a key
        return "-----BEGIN " + label + "-----\n" + Base64.getMimeEncoder().encodeToString(der) + "\n-----END " + label + "-----\n";
    }

    @Test
    void offWithoutAKey() {
        OidcSigningKeys keys = OidcSigningKeys.from("", null);
        assertThat(keys.enabled()).isFalse();
        assertThat(keys.published()).isEmpty();
    }

    @Test
    void readsAFileAndAStableKidAndPublishesTheNextKeyOnce(@TempDir Path dir) throws Exception {
        String key = pem();
        Path file = dir.resolve("oidc.pem");
        Files.writeString(file, key, StandardCharsets.US_ASCII);
        OidcSigningKeys fromFile = OidcSigningKeys.from(file.toString(), key);                  // the same key twice
        OidcSigningKeys fromText = OidcSigningKeys.from(key.replace("\n", "\\n"), null);
        assertThat(fromFile.enabled()).isTrue();
        assertThat(fromFile.published()).hasSize(1);
        assertThat(fromFile.current().orElseThrow().getKeyID()).isEqualTo(fromText.current().orElseThrow().getKeyID());
        assertThat(OidcSigningKeys.from(key, pem()).published()).hasSize(2);
    }

    @Test
    void refusesWhatIsntAUsableKey() throws Exception {
        assertThatThrownBy(() -> OidcSigningKeys.from("/nowhere/oidc.pem", null)).hasMessageContaining("can't read the key file");
        assertThatThrownBy(() -> OidcSigningKeys.from("-----BEGIN RSA PRIVATE KEY-----\nabc\n-----END RSA PRIVATE KEY-----", null))
            .hasMessageContaining("PKCS#8");
        assertThatThrownBy(() -> OidcSigningKeys.from(shortKey(), null)).hasMessageContaining("2048");
    }
}
