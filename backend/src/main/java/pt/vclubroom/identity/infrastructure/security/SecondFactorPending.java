package pt.vclubroom.identity.infrastructure.security;

import java.io.Serial;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticatedPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * A session whose password or Login with 42 was right, waiting for the second factor (E23-S02). It is an anonymous
 * authentication on purpose: every rule that needs someone signed in refuses it, and Spring Security answers with the
 * entry point (401, or the login page), never 403. The full authentication is kept inside, to be put in place once the
 * code is right. Its name is the user's id, so revoking a user's sessions also ends a waiting one.
 */
public final class SecondFactorPending extends AnonymousAuthenticationToken {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Long enough to find the phone; after that, signing in starts again. */
    public static final Duration TIMEOUT = Duration.ofMinutes(10);

    public record Waiting(UUID userId) implements AuthenticatedPrincipal, java.io.Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        public String getName() {
            return userId.toString();
        }
    }

    private final Authentication completed;
    private final Instant since;

    SecondFactorPending(UUID userId, Authentication completed, Instant since) {
        super("second-factor", new Waiting(userId), List.of(new SimpleGrantedAuthority("SECOND_FACTOR_PENDING")));
        this.completed = completed;
        this.since = since;
    }

    public UUID userId() {
        return ((Waiting) getPrincipal()).userId();
    }

    Authentication completed() {
        return completed;
    }

    boolean expiredAt(Instant now) {
        return since.plus(TIMEOUT).isBefore(now);
    }
}
