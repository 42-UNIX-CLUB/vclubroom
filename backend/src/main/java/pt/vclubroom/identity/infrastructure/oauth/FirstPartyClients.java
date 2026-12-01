package pt.vclubroom.identity.infrastructure.oauth;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * First-party platforms registered from configuration (E28-S03): UC.OS signs people in with OpenID Connect as the
 * confidential client "uc-os" (client_secret_basic, PKCE, refresh tokens), asking for "openid uc-os:connect", which
 * gives claims and no API access. It's outside anyone's app limit and not editable in Settings; people consent like
 * for any app. Updated at every start (secret, redirect URI), under a fixed id so every instance updates the same row.
 */
@Component
class FirstPartyClients {

    /** The only scope beside openid a first-party client gets; restricted to it (users' apps get API areas only). */
    static final String UCOS_SCOPE = "uc-os:connect";

    private static final Logger log = LoggerFactory.getLogger(FirstPartyClients.class);

    private final RegisteredClientRepository clients;
    private final PasswordEncoder passwords;
    private final OidcSigningKeys keys;
    private final String clientId;
    private final String secret;
    private final String redirectUri;

    FirstPartyClients(RegisteredClientRepository clients, PasswordEncoder passwords, OidcSigningKeys keys,
                      @Value("${app.oidc.clients.uc-os.id:uc-os}") String clientId,
                      @Value("${app.oidc.clients.uc-os.secret:}") String secret,
                      @Value("${app.oidc.clients.uc-os.redirect-uri:}") String redirectUri) {
        this.clients = clients;
        this.passwords = passwords;
        this.keys = keys;
        this.clientId = clientId;
        this.secret = secret;
        this.redirectUri = redirectUri;
    }

    @EventListener(ApplicationReadyEvent.class)
    void register() {
        if (!StringUtils.hasText(secret) || !StringUtils.hasText(redirectUri)) {
            return;                                                     // not configured: no first-party client
        }
        if (!keys.enabled()) {
            log.warn("The {} client is configured but OpenID Connect is off (no APP_OIDC_SIGNING_KEY): its sign-in can't work", clientId);
        }
        String id = UUID.nameUUIDFromBytes(("first-party-client:" + clientId).getBytes(StandardCharsets.UTF_8)).toString();
        RegisteredClient existing = clients.findById(id);
        clients.save(RegisteredClient.withId(id)
            .clientId(clientId)
            .clientIdIssuedAt(existing == null ? null : existing.getClientIdIssuedAt())
            .clientSecret(passwords.encode(secret))
            .clientName("UC.OS")
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
            .redirectUri(redirectUri)
            .scope(OidcScopes.OPENID)
            .scope(UCOS_SCOPE)
            .clientSettings(ClientSettings.builder().requireProofKey(true).requireAuthorizationConsent(true).build())
            .tokenSettings(TokenSettings.builder()
                .accessTokenFormat(OAuth2TokenFormat.REFERENCE)
                .accessTokenTimeToLive(Duration.ofHours(1))
                .refreshTokenTimeToLive(Duration.ofDays(30))
                .reuseRefreshTokens(false)
                .build())
            .build());
        log.info("First-party client {} registered, redirecting to {}", clientId, redirectUri);
    }
}
