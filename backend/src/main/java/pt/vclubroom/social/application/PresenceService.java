package pt.vclubroom.social.application;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.identity.api.Blocks;
import pt.vclubroom.shared.error.InvalidRequestException;
import pt.vclubroom.social.api.Presence;

/**
 * Presence like Discord's (E32-S06). The app sends a heartbeat every minute while open, saying whether its person is
 * active; Redis keeps the last one for HEARTBEAT_TTL, shared by every backend instance. No heartbeat: offline. Idle
 * (no input for 10 minutes, decided by the app): away. On top, what people chose: Busy (shown busy, notifications not
 * emailed) or Invisible (shown offline), and a custom status. Nothing shows across a block, either way.
 */
@Service
public class PresenceService implements Presence {

    static final Duration HEARTBEAT_TTL = Duration.ofSeconds(150);
    static final int MAX_LOOKUP = 100;
    private static final String KEY = "presence:";

    private final StringRedisTemplate redis;
    private final NamedParameterJdbcTemplate jdbc;
    private final Blocks blocks;
    private final Clock clock;

    PresenceService(StringRedisTemplate redis, NamedParameterJdbcTemplate jdbc, Blocks blocks, Clock clock) {
        this.redis = redis;
        this.jdbc = jdbc;
        this.blocks = blocks;
        this.clock = clock;
    }

    /** The app is open; active: its person used it in the last 10 minutes. */
    public void heartbeat(UUID me, boolean active) {
        redis.opsForValue().set(KEY + me, active ? "active" : "idle", HEARTBEAT_TTL);
    }

    @Transactional(readOnly = true)
    public MyStatus myStatus(UUID me) {
        return statuses(List.of(me)).getOrDefault(me, new MyStatus("AUTO", null, null, null));
    }

    @Transactional
    public MyStatus change(UUID me, MyStatus status) {
        String mode = status == null || status.mode() == null ? "AUTO" : status.mode();
        if (!Set.of("AUTO", "BUSY", "INVISIBLE").contains(mode)) {
            throw new InvalidRequestException("STATUS_MODE_INVALID", "Choose online, busy or invisible.");
        }
        String text = status == null || status.text() == null || status.text().isBlank() ? null : status.text().strip();
        String emoji = status == null || status.emoji() == null || status.emoji().isBlank() ? null : status.emoji().strip();
        if (text != null && text.codePointCount(0, text.length()) > 80) {
            throw new InvalidRequestException("STATUS_TEXT_TOO_LONG", "A status has up to 80 characters.");
        }
        if (emoji != null && !pt.vclubroom.shared.text.Emoji.isSingle(emoji)) {
            throw new InvalidRequestException("STATUS_EMOJI_INVALID", "Pick one emoji.");
        }
        Instant expires = text == null && emoji == null ? null : status.expiresAt();
        jdbc.update("""
            insert into social.statuses (user_id, mode, text, emoji, expires_at) values (:me, :mode, :text, :emoji, :expires)
            on conflict (user_id) do update set mode = excluded.mode, text = excluded.text, emoji = excluded.emoji,
                                                expires_at = excluded.expires_at""",
            new MapSqlParameterSource("me", me).addValue("mode", mode).addValue("text", text).addValue("emoji", emoji)
                .addValue("expires", expires == null ? null : Timestamp.from(expires)));
        return myStatus(me);
    }

    /** Presence of up to 100 people as I see them (myself included, as others see me). */
    @Transactional(readOnly = true)
    public List<PresenceView> of(UUID me, Collection<UUID> userIds) {
        List<UUID> ids = userIds.stream().distinct().limit(MAX_LOOKUP).toList();
        if (ids.isEmpty()) {
            return List.of();
        }
        Set<UUID> hidden = new HashSet<>(blocks.blockedBy(me));
        hidden.addAll(blocks.blockersOf(me));
        List<String> beats = redis.opsForValue().multiGet(ids.stream().map(id -> KEY + id).toList());
        Map<UUID, MyStatus> chosen = statuses(ids);
        List<PresenceView> views = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            UUID id = ids.get(i);
            String beat = beats == null ? null : beats.get(i);
            MyStatus status = chosen.getOrDefault(id, new MyStatus("AUTO", null, null, null));
            if (hidden.contains(id) || "INVISIBLE".equals(status.mode())) {
                views.add(new PresenceView(id, "OFFLINE", null, null, null));
                continue;
            }
            String state = beat == null ? "OFFLINE" : "BUSY".equals(status.mode()) ? "BUSY" : "active".equals(beat) ? "ONLINE" : "AWAY";
            views.add(new PresenceView(id, state, status.text(), status.emoji(), status.expiresAt()));
        }
        return views;
    }

    @Override
    @Transactional(readOnly = true)
    public Set<UUID> busy(Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Set.of();
        }
        return Set.copyOf(jdbc.queryForList("select user_id from social.statuses where mode = 'BUSY' and user_id in (:ids)",
            new MapSqlParameterSource("ids", userIds), UUID.class));
    }

    /** Chosen statuses, with custom statuses past their expiry left out. */
    private Map<UUID, MyStatus> statuses(Collection<UUID> ids) {
        Map<UUID, MyStatus> result = new HashMap<>();
        Instant now = clock.instant();
        jdbc.query("select * from social.statuses where user_id in (:ids)", new MapSqlParameterSource("ids", ids), rs -> {
            Timestamp expires = rs.getTimestamp("expires_at");
            boolean expired = expires != null && !expires.toInstant().isAfter(now);
            result.put(rs.getObject("user_id", UUID.class), new MyStatus(rs.getString("mode"),
                expired ? null : rs.getString("text"), expired ? null : rs.getString("emoji"),
                expired || expires == null ? null : expires.toInstant()));
        });
        return result;
    }
}
