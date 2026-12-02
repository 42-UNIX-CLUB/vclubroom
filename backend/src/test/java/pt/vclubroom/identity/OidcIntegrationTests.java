package pt.vclubroom.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pt.vclubroom.TestRequests.user;

import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import jakarta.servlet.http.Cookie;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.UriComponentsBuilder;
import pt.vclubroom.TestcontainersConfiguration;
import pt.vclubroom.identity.api.PlatformRole;
import pt.vclubroom.identity.domain.FortyTwoProfile;
import pt.vclubroom.identity.domain.User;
import pt.vclubroom.identity.infrastructure.security.SecondFactorSessions;
import pt.vclubroom.identity.persistence.UserRepository;

/**
 * OpenID Connect (E28-S01, E28-S02 claims): discovery, RS256 ID tokens signed by the configured key and verifiable with the JWKS, the
 * next key published before a switch, nonce, PKCE; and the claims first-party platforms need (E28-S02, E28-S04).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OidcIntegrationTests {

    private static final String CALLBACK = "http://127.0.0.1:8090/auth/callback";
    private static final KeyPair CURRENT = rsa();
    private static final KeyPair NEXT = rsa();

    @DynamicPropertySource
    static void keys(DynamicPropertyRegistry registry) {
        registry.add("app.oidc.signing-key", () -> pem(CURRENT).replace("\n", "\\n"));   // one line, as in a .env
        registry.add("app.oidc.next-signing-key", () -> pem(NEXT));
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    RegisteredClientRepository clients;

    @Autowired
    PasswordEncoder passwords;

    @Value("${app.public-url}")
    String issuer;

    @Autowired
    @SuppressWarnings("rawtypes")
    SessionRepository sessions;

    /** A browser session (in Redis, as the app keeps them) whose sign-in happened as amr says, just now. */
    @SuppressWarnings("unchecked")
    private Cookie signedIn(String amr) {
        Session session = sessions.createSession();
        session.setAttribute(SecondFactorSessions.AMR, amr);
        session.setAttribute(SecondFactorSessions.AUTH_TIME, Instant.now());
        sessions.save(session);
        return new Cookie("SESSION", Base64.getEncoder().encodeToString(session.getId().getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void discoveryNamesTheIssuerKeysAndPkce() throws Exception {
        mvc.perform(get("/.well-known/openid-configuration"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.issuer").value(issuer))
            .andExpect(jsonPath("$.authorization_endpoint").value(issuer + "/oauth2/authorize"))
            .andExpect(jsonPath("$.token_endpoint").value(issuer + "/oauth2/token"))
            .andExpect(jsonPath("$.jwks_uri").value(issuer + "/oauth2/jwks"))
            .andExpect(jsonPath("$.code_challenge_methods_supported", hasItem("S256")))
            .andExpect(jsonPath("$.id_token_signing_alg_values_supported", hasItem("RS256")))
            .andExpect(jsonPath("$.token_endpoint_auth_methods_supported", hasItem("client_secret_basic")));

        JWKSet jwks = JWKSet.parse(mvc.perform(get("/oauth2/jwks")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(jwks.getKeys()).hasSize(2);                                    // the current key, then the next one
        assertThat(jwks.getKeys()).allSatisfy(key -> assertThat(key.isPrivate()).isFalse());
    }

    @Test
    void anIdTokenIsSignedByTheCurrentKeyAndCarriesTheNonce() throws Exception {
        User ada = users.save(User.createLocal("oidc-" + UUID.randomUUID().toString().substring(0, 8), "Ada",
            UUID.randomUUID() + "@example.test", "{noop}x", PlatformRole.USER, Instant.now()));
        String clientId = "oidc-test-" + UUID.randomUUID().toString().substring(0, 8);
        String secret = "s3cr+t%" + UUID.randomUUID();                          // "+" and "%" survive form-encoding
        clients.save(RegisteredClient.withId(UUID.randomUUID().toString()).clientId(clientId)
            .clientSecret(passwords.encode(secret))
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri(CALLBACK).scope("openid")
            .clientSettings(ClientSettings.builder().requireProofKey(true).requireAuthorizationConsent(false).build())
            .build());
        String verifier = UUID.randomUUID() + "-" + UUID.randomUUID();
        String nonce = UUID.randomUUID().toString();

        String redirect = mvc.perform(get("/oauth2/authorize").queryParam("response_type", "code").queryParam("client_id", clientId)
                .queryParam("redirect_uri", CALLBACK).queryParam("scope", "openid").queryParam("state", "st").queryParam("nonce", nonce)
                .queryParam("code_challenge", challenge(verifier)).queryParam("code_challenge_method", "S256")
                .cookie(signedIn("pwd otp"))
                .with(user(ada.id(), false)))
            .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        assertThat(redirect).startsWith(CALLBACK + "?code=");
        String code = query(redirect, "code");

        String basic = "Basic " + Base64.getEncoder().encodeToString((form(clientId) + ":" + form(secret)).getBytes(StandardCharsets.UTF_8));
        String tokens = mvc.perform(post("/oauth2/token").header(HttpHeaders.AUTHORIZATION, basic)
                .param("grant_type", "authorization_code").param("code", code).param("redirect_uri", CALLBACK)
                .param("client_id", clientId)                                                // alongside Basic, as UC.OS sends it
                .param("code_verifier", verifier))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        SignedJWT idToken = SignedJWT.parse(JsonPath.read(tokens, "$.id_token"));
        assertThat(idToken.getHeader().getAlgorithm().getName()).isEqualTo("RS256");
        JWKSet jwks = JWKSet.parse(mvc.perform(get("/oauth2/jwks")).andReturn().getResponse().getContentAsString());
        RSAKey signer = (RSAKey) jwks.getKeyByKeyId(idToken.getHeader().getKeyID());
        assertThat(signer).as("the ID token's kid is in the JWKS").isNotNull();
        assertThat(signer.toRSAPublicKey()).isEqualTo(CURRENT.getPublic());          // signed by the current key, not the next
        assertThat(idToken.verify(new RSASSAVerifier(signer))).isTrue();

        JWTClaimsSet claims = idToken.getJWTClaimsSet();
        assertThat(claims.getIssuer()).isEqualTo(issuer);
        assertThat(claims.getAudience()).contains(clientId);
        assertThat(claims.getSubject()).isNotBlank();
        assertThat(claims.getStringClaim("nonce")).isEqualTo(nonce);
        assertThat(claims.getExpirationTime()).isAfter(new Date());
        assertThat(claims.getIssueTime()).isNotNull();
        assertThat(claims.getClaim("auth_time")).as("when the sign-in completed (E28-S04), a JSON number")
            .isInstanceOf(Number.class);

        // E28-S02: the claims first-party platforms need, with UC.OS's types. Ada is a local account.
        assertThat(claims.getSubject()).isEqualTo(ada.id().toString());
        assertThat(claims.getClaim("status")).isEqualTo("active");
        assertThat(claims.getClaim("ft_linked")).isEqualTo(false);                               // a JSON boolean
        assertThat(claims.getClaim("preferred_username")).isEqualTo(ada.login());
        assertThat(claims.getClaim("login")).as("only when linked to 42").isNull();
        assertThat(claims.getClaim("ft_active")).isNull();
        assertThat(claims.getStringListClaim("amr")).containsExactly("pwd", "otp");                // a JSON array

        mvc.perform(post("/oauth2/token").header(HttpHeaders.AUTHORIZATION, basic)
                .param("grant_type", "authorization_code").param("code", code).param("redirect_uri", CALLBACK)
                .param("code_verifier", "not-the-verifier"))
            .andExpect(status().isBadRequest());                                                // codes and PKCE work once
    }

    @Test
    void aFortyTwoAccountIsLinkedWithItsLoginAndActiveState() throws Exception {
        long ftId = Math.abs(UUID.randomUUID().getMostSignificantBits() % 1_000_000_000L);
        String login = "ft" + Long.toString(ftId, 36);
        User student = users.save(User.registerFromFortyTwo(new FortyTwoProfile(ftId, login, login + "@student.example", "Stu Dent", null,
            2024, "october", false, false, List.of("Lisboa"), List.of("42cursus"), true), Instant.now(), false));
        JWTClaimsSet claims = idTokenFor(student, "ext");
        assertThat(claims.getClaim("ft_linked")).isEqualTo(true);
        assertThat(claims.getClaim("login")).isEqualTo(login);
        assertThat(claims.getClaim("preferred_username")).isEqualTo(login);
        assertThat(claims.getClaim("ft_active")).isEqualTo(true);                               // a JSON boolean
        assertThat(claims.getStringListClaim("amr")).containsExactly("ext");
    }

    @Autowired
    pt.vclubroom.identity.application.OAuthAppService apps;

    /** E31-S01: an app made in Settings › Your apps signs people in after their consent, with the standard claims only. */
    @Test
    void anAppSignsPeopleInAfterConsentWithTheStandardClaimsOnly() throws Exception {
        User owner = users.save(User.createLocal("oidc-" + UUID.randomUUID().toString().substring(0, 8), "Omar",
            UUID.randomUUID() + "@example.test", "{noop}x", PlatformRole.USER, Instant.now()));
        User ada = users.save(User.createLocal("oidc-" + UUID.randomUUID().toString().substring(0, 8), "Ada Lovelace",
            UUID.randomUUID() + "@example.test", "{noop}x", PlatformRole.USER, Instant.now()));
        var app = apps.register(owner.id(), new pt.vclubroom.identity.application.AppDetails("Club site", null, null, List.of(CALLBACK)), true);
        String clientId = app.app().clientId();
        String verifier = UUID.randomUUID() + "-" + UUID.randomUUID();

        // "openid" alone asks for consent too, and the consent page shows it.
        String consentPage = mvc.perform(appAuthorize(clientId, verifier).cookie(signedIn("pwd")).with(user(ada.id(), false)))
            .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        assertThat(consentPage).contains("/oauth/consent?");
        mvc.perform(get("/api/oauth/consent").param("client_id", clientId).param("scope", "openid").with(user(ada.id(), false)))
            .andExpect(jsonPath("$.scopes[0]").value("openid"));
        String back = JsonPath.read(mvc.perform(post("/oauth2/authorize").param("client_id", clientId).param("state", query(consentPage, "state"))
                .param("scope", "openid").accept(MediaType.APPLICATION_JSON).with(user(ada.id(), false)))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), "$.redirectUri");
        assertThat(back).startsWith(CALLBACK + "?code=");

        String basic = "Basic " + Base64.getEncoder().encodeToString((clientId + ":" + app.clientSecret()).getBytes(StandardCharsets.UTF_8));
        String tokens = mvc.perform(post("/oauth2/token").header(HttpHeaders.AUTHORIZATION, basic).param("grant_type", "authorization_code")
                .param("code", query(back, "code")).param("redirect_uri", CALLBACK).param("code_verifier", verifier))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JWTClaimsSet claims = SignedJWT.parse(JsonPath.read(tokens, "$.id_token")).getJWTClaimsSet();
        assertThat(claims.getSubject()).isEqualTo(ada.id().toString());
        assertThat(claims.getClaim("preferred_username")).isEqualTo(ada.login());
        assertThat(claims.getClaim("name")).isEqualTo("Ada Lovelace");
        assertThat(claims.getStringListClaim("amr")).containsExactly("pwd");
        assertThat(claims.getClaims()).doesNotContainKeys("status", "ft_linked", "ft_active", "login");   // first-party only

        // Allowed once, it isn't asked again.
        String again = mvc.perform(appAuthorize(clientId, verifier).cookie(signedIn("pwd")).with(user(ada.id(), false)))
            .andReturn().getResponse().getRedirectedUrl();
        assertThat(again).startsWith(CALLBACK + "?code=");
    }

    /** E31-S01: Cancel on the consent page means no sign-in, even though "openid" needs nothing else. */
    @Test
    void cancellingConsentMeansNoSignIn() throws Exception {
        User owner = users.save(User.createLocal("oidc-" + UUID.randomUUID().toString().substring(0, 8), "Omar",
            UUID.randomUUID() + "@example.test", "{noop}x", PlatformRole.USER, Instant.now()));
        User ada = users.save(User.createLocal("oidc-" + UUID.randomUUID().toString().substring(0, 8), "Ada",
            UUID.randomUUID() + "@example.test", "{noop}x", PlatformRole.USER, Instant.now()));
        var app = apps.register(owner.id(), new pt.vclubroom.identity.application.AppDetails("Club site", null, null, List.of(CALLBACK)), false);
        String consentPage = mvc.perform(appAuthorize(app.app().clientId(), UUID.randomUUID() + "-" + UUID.randomUUID())
                .cookie(signedIn("pwd")).with(user(ada.id(), false)))
            .andReturn().getResponse().getRedirectedUrl();
        String back = JsonPath.read(mvc.perform(post("/oauth2/authorize").param("client_id", app.app().clientId())
                .param("state", query(consentPage, "state")).accept(MediaType.APPLICATION_JSON).with(user(ada.id(), false)))
            .andReturn().getResponse().getContentAsString(), "$.redirectUri");
        assertThat(back).contains("error=access_denied").doesNotContain("code=");
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder appAuthorize(String clientId, String verifier) throws Exception {
        return get("/oauth2/authorize").queryParam("response_type", "code").queryParam("client_id", clientId)
            .queryParam("redirect_uri", CALLBACK).queryParam("scope", "openid").queryParam("state", "st").queryParam("nonce", "n")
            .queryParam("code_challenge", challenge(verifier)).queryParam("code_challenge_method", "S256");
    }

    /** The whole flow for one person, signed in as amr says; the verified ID token's claims. */
    private JWTClaimsSet idTokenFor(User who, String amr) throws Exception {
        String clientId = "oidc-test-" + UUID.randomUUID().toString().substring(0, 8);
        String secret = UUID.randomUUID().toString();
        clients.save(RegisteredClient.withId(UUID.randomUUID().toString()).clientId(clientId).clientSecret(passwords.encode(secret))
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE).redirectUri(CALLBACK).scope("openid")
            .clientSettings(ClientSettings.builder().requireProofKey(true).requireAuthorizationConsent(false).build()).build());
        String verifier = UUID.randomUUID() + "-" + UUID.randomUUID();
        String redirect = mvc.perform(get("/oauth2/authorize").queryParam("response_type", "code").queryParam("client_id", clientId)
                .queryParam("redirect_uri", CALLBACK).queryParam("scope", "openid").queryParam("state", "st").queryParam("nonce", "n")
                .queryParam("code_challenge", challenge(verifier)).queryParam("code_challenge_method", "S256")
                .cookie(signedIn(amr))
                .with(user(who.id(), false)))
            .andReturn().getResponse().getRedirectedUrl();
        String basic = "Basic " + Base64.getEncoder().encodeToString((clientId + ":" + secret).getBytes(StandardCharsets.UTF_8));
        String tokens = mvc.perform(post("/oauth2/token").header(HttpHeaders.AUTHORIZATION, basic).param("grant_type", "authorization_code")
                .param("code", query(redirect, "code")).param("redirect_uri", CALLBACK).param("code_verifier", verifier))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        SignedJWT idToken = SignedJWT.parse(JsonPath.read(tokens, "$.id_token"));
        assertThat(idToken.verify(new RSASSAVerifier((RSAKey) JWKSet.parse(mvc.perform(get("/oauth2/jwks")).andReturn().getResponse()
            .getContentAsString()).getKeyByKeyId(idToken.getHeader().getKeyID())))).isTrue();
        return idToken.getJWTClaimsSet();
    }

    private static String form(String value) {
        return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String query(String url, String name) {
        String value = UriComponentsBuilder.fromUriString(url).build().getQueryParams().getFirst(name);
        return value == null ? null : URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static String challenge(String verifier) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
    }

    private static KeyPair rsa() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String pem(KeyPair pair) {
        String base64 = Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII)).encodeToString(pair.getPrivate().getEncoded());
        return "-----BEGIN PRIVATE KEY-----\n" + base64 + "\n-----END PRIVATE KEY-----\n";
    }
}
