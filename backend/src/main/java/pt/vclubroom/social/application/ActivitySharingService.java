package pt.vclubroom.social.application;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Settings › Friends: "Share my activity with friends" (E30-S01, owner's decision: on by default). */
@Service
public class ActivitySharingService {

    private final JdbcTemplate jdbc;

    ActivitySharingService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public ActivitySharing get(UUID me) {
        return new ActivitySharing(jdbc.query("select share_activity from social.settings where user_id = ?",
            (rs, n) -> rs.getBoolean(1), me).stream().findFirst().orElse(true));
    }

    @Transactional
    public ActivitySharing change(UUID me, boolean share) {
        jdbc.update("""
            insert into social.settings (user_id, share_activity) values (?, ?)
            on conflict (user_id) do update set share_activity = excluded.share_activity""", me, share);
        return new ActivitySharing(share);
    }
}
