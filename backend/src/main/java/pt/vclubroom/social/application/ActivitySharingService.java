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
        return jdbc.query("select share_activity, share_closed_club_joins from social.settings where user_id = ?",
            (rs, n) -> new ActivitySharing(rs.getBoolean(1), rs.getBoolean(2)), me).stream().findFirst()
            .orElse(new ActivitySharing(true, false));
    }

    /** closedClubJoins null: unchanged (older clients send only shareWithFriends). */
    @Transactional
    public ActivitySharing change(UUID me, boolean share, Boolean closedClubJoins) {
        boolean closed = closedClubJoins != null ? closedClubJoins : Boolean.TRUE.equals(get(me).shareClosedClubJoins());
        jdbc.update("""
            insert into social.settings (user_id, share_activity, share_closed_club_joins) values (?, ?, ?)
            on conflict (user_id) do update set share_activity = excluded.share_activity,
                share_closed_club_joins = excluded.share_closed_club_joins""", me, share, closed);
        return new ActivitySharing(share, closed);
    }

    /** U-20: whether this person's join to a club that isn't open may show to friends. */
    @Transactional(readOnly = true)
    public boolean sharesClosedClubJoins(UUID me) {
        return Boolean.TRUE.equals(get(me).shareClosedClubJoins());
    }
}
