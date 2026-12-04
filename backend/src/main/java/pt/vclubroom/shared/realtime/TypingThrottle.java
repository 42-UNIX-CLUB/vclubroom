package pt.vclubroom.shared.realtime;

import java.time.Clock;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * E40-S01: "someone is typing" pushes at most once per person and room every two seconds, whatever a client sends.
 * Per instance and in memory: a missed or doubled signal only shifts when the line fades (6 s after the last one).
 */
public final class TypingThrottle {

    static final Duration GAP = Duration.ofSeconds(2);

    private final ConcurrentHashMap<String, Long> last = new ConcurrentHashMap<>();
    private final Clock clock;

    public TypingThrottle(Clock clock) {
        this.clock = clock;
    }

    /** True when this person's typing in this room should be pushed now. */
    public boolean allow(UUID userId, UUID roomId) {
        long now = clock.millis();
        if (last.size() > 10_000) {
            last.values().removeIf(at -> now - at > GAP.toMillis());       // old entries, so the map stays small
        }
        boolean[] allowed = {false};
        last.compute(userId + ":" + roomId, (key, at) -> {
            if (at == null || now - at >= GAP.toMillis()) {
                allowed[0] = true;
                return now;
            }
            return at;
        });
        return allowed[0];
    }
}
