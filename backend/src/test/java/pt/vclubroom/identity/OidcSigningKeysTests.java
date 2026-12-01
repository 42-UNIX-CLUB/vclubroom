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

    private static String pem(int bits) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(bits);
        return "-----BEGIN PRIVATE KEY-----\n" + Base64.getMimeEncoder().encodeToString(generator.generateKeyPair().getPrivate().getEncoded())
            + "\n-----END PRIVATE KEY-----\n";
    }

    @Test
    void offWithoutAKey() {
        OidcSigningKeys keys = OidcSigningKeys.from("", null);
        assertThat(keys.enabled()).isFalse();
        assertThat(keys.published()).isEmpty();
    }

    @Test
    void readsAFileAndAStableKidAndPublishesTheNextKeyOnce(@TempDir Path dir) throws Exception {
        String key = pem(2048);
        Path file = dir.resolve("oidc.pem");
        Files.writeString(file, key, StandardCharsets.US_ASCII);
        OidcSigningKeys fromFile = OidcSigningKeys.from(file.toString(), key);                  // the same key twice
        OidcSigningKeys fromText = OidcSigningKeys.from(key.replace("\n", "\\n"), null);
        assertThat(fromFile.enabled()).isTrue();
        assertThat(fromFile.published()).hasSize(1);
        assertThat(fromFile.current().orElseThrow().getKeyID()).isEqualTo(fromText.current().orElseThrow().getKeyID());
        assertThat(OidcSigningKeys.from(key, pem(2048)).published()).hasSize(2);
    }

    @Test
    void refusesWhatIsntAUsableKey() throws Exception {
        assertThatThrownBy(() -> OidcSigningKeys.from("/nowhere/oidc.pem", null)).hasMessageContaining("can't read the key file");
        assertThatThrownBy(() -> OidcSigningKeys.from("-----BEGIN RSA PRIVATE KEY-----\nabc\n-----END RSA PRIVATE KEY-----", null))
            .hasMessageContaining("PKCS#8");
        assertThatThrownBy(() -> OidcSigningKeys.from(pem(1024), null)).hasMessageContaining("2048");
    }
}
