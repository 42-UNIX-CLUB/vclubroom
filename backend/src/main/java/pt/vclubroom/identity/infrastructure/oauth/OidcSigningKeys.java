package pt.vclubroom.identity.infrastructure.oauth;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import org.springframework.util.StringUtils;

/**
 * The OpenID Connect signing keys (E28-S01): RS256, from configuration, so every backend instance signs with the same
 * key and clients can cache the JWKS by kid (its RFC 7638 thumbprint). The next key, when set, is published in the JWKS
 * before the switch, so cached JWKS keep working. Each value is a PKCS#8 PEM ("-----BEGIN PRIVATE KEY-----", newlines
 * may be written as \n) or the path of a file holding one. No current key: OpenID Connect stays off.
 */
public final class OidcSigningKeys {

    private final RSAKey current;
    private final RSAKey next;

    private OidcSigningKeys(RSAKey current, RSAKey next) {
        this.current = current;
        this.next = next;
    }

    public static OidcSigningKeys from(String currentKey, String nextKey) {
        return new OidcSigningKeys(parse(currentKey, "app.oidc.signing-key"), parse(nextKey, "app.oidc.next-signing-key"));
    }

    public boolean enabled() {
        return current != null;
    }

    /** The key that signs ID tokens. */
    public Optional<RSAKey> current() {
        return Optional.ofNullable(current);
    }

    /** What the JWKS publishes: the current key, then the next one (public parts only). */
    public List<RSAKey> published() {
        List<RSAKey> keys = new ArrayList<>();
        if (current != null) {
            keys.add(current);
        }
        if (next != null && !next.getKeyID().equals(current == null ? null : current.getKeyID())) {
            keys.add(next);
        }
        return keys;
    }

    private static RSAKey parse(String value, String property) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String pem = value.contains("-----BEGIN") ? value.replace("\\n", "\n") : read(value.strip(), property);
        if (!pem.contains("-----BEGIN PRIVATE KEY-----")) {
            throw new IllegalStateException(property + " must be an RSA private key in PKCS#8 PEM (\"-----BEGIN PRIVATE KEY-----\")"
                + " or the path of a file holding one. Convert an older key with: openssl pkcs8 -topk8 -nocrypt -in old.pem");
        }
        String base64 = pem.replaceAll("-----(BEGIN|END) PRIVATE KEY-----", "").replaceAll("\\s", "");
        try {
            KeyFactory rsa = KeyFactory.getInstance("RSA");
            RSAPrivateCrtKey privateKey = (RSAPrivateCrtKey) rsa.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(base64)));
            if (privateKey.getModulus().bitLength() < 2048) {
                throw new IllegalStateException(property + " must be at least 2048 bits");
            }
            RSAPublicKey publicKey = (RSAPublicKey) rsa.generatePublic(new RSAPublicKeySpec(privateKey.getModulus(), privateKey.getPublicExponent()));
            return new RSAKey.Builder(publicKey).privateKey(privateKey).keyUse(KeyUse.SIGNATURE).algorithm(JWSAlgorithm.RS256)
                .keyIDFromThumbprint().build();
        } catch (GeneralSecurityException | IllegalArgumentException | ClassCastException | JOSEException e) {
            throw new IllegalStateException(property + " isn't a readable RSA private key: " + e.getMessage(), e);
        }
    }

    private static String read(String path, String property) {
        try {
            return Files.readString(Path.of(path), StandardCharsets.US_ASCII);
        } catch (IOException e) {
            throw new IllegalStateException(property + ": can't read the key file " + path + ": " + e.getMessage(), e);
        }
    }
}
