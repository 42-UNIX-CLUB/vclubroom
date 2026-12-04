package pt.vclubroom.identity.infrastructure.security;

import jakarta.servlet.http.HttpSession;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * E37-S01: "the next Login with 42 links this account", kept in the session for five minutes after the proof. The
 * 42 sign-in reads it to link instead of signing in, and the login handlers to send the browser back to Settings.
 */
public final class FortyTwoLinkIntent {

    static final String ATTRIBUTE = FortyTwoLinkIntent.class.getName();
    private static final long VALID_SECONDS = 300;

    private record Intent(UUID userId, Instant until) implements java.io.Serializable { }

    private FortyTwoLinkIntent() {
    }

    public static void start(HttpSession session, UUID userId) {
        session.setAttribute(ATTRIBUTE, new Intent(userId, Instant.now().plusSeconds(VALID_SECONDS)));
    }

    /** The account to link, if this request's session started a link in the last five minutes. */
    static Optional<UUID> current() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return Optional.empty();
        }
        HttpSession session = attributes.getRequest().getSession(false);
        return session == null ? Optional.empty() : of(session);
    }

    static Optional<UUID> of(HttpSession session) {
        return session.getAttribute(ATTRIBUTE) instanceof Intent intent && intent.until().isAfter(Instant.now())
            ? Optional.of(intent.userId()) : Optional.empty();
    }

    /** Whether this session had a link going (even an expired one); clears it either way. */
    static boolean finish(HttpSession session) {
        if (session == null || session.getAttribute(ATTRIBUTE) == null) {
            return false;
        }
        session.removeAttribute(ATTRIBUTE);
        return true;
    }
}
