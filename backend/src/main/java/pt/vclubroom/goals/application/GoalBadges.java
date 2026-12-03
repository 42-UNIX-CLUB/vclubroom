package pt.vclubroom.goals.application;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.club.api.ClubCatalog;
import pt.vclubroom.club.api.ClubSnapshot;

/** Badges on profiles (E36-S03), per club; "Show my badges on my profile" is on unless the person turned it off. */
@Service
public class GoalBadges {

    /** goalTitle and cadence: the goal that earned it, while it exists (for words like "7 days in a row: Code 30 min"). */
    public record Badge(String kind, UUID clubId, String clubSlug, String clubName, Instant earnedAt, String goalTitle, String cadence) { }

    /** shown: whether the person shows them (only told to themselves; others just get an empty list when hidden). */
    public record Badges(Boolean shown, List<Badge> badges) { }

    private final NamedParameterJdbcTemplate jdbc;
    private final ClubCatalog clubs;

    GoalBadges(NamedParameterJdbcTemplate jdbc, ClubCatalog clubs) {
        this.jdbc = jdbc;
        this.clubs = clubs;
    }

    @Transactional(readOnly = true)
    public Badges of(UUID viewer, UUID person) {
        boolean me = viewer.equals(person);
        boolean shown = shown(person);
        if (!shown && !me) {
            return new Badges(null, List.of());
        }
        var rows = jdbc.queryForList("""
            select b.club_id, b.kind, b.earned_at, g.title as goal_title, g.cadence from goals.badges b
            left join goals.goals g on g.id = b.goal_id where b.user_id = :p order by b.earned_at""",
            new MapSqlParameterSource("p", person));
        Map<UUID, ClubSnapshot> byId = clubs.findByIds(rows.stream().map(r -> (UUID) r.get("club_id")).collect(Collectors.toSet()));
        List<Badge> badges = rows.stream().filter(r -> byId.containsKey((UUID) r.get("club_id"))).map(r -> {
            ClubSnapshot c = byId.get((UUID) r.get("club_id"));
            return new Badge((String) r.get("kind"), c.id(), c.slug(), c.name(), ((Timestamp) r.get("earned_at")).toInstant(),
                (String) r.get("goal_title"), (String) r.get("cadence"));
        }).toList();
        return new Badges(me ? shown : null, badges);
    }

    @Transactional
    public Badges show(UUID me, boolean shown) {
        jdbc.update("insert into goals.badge_settings (user_id, shown) values (:me, :shown) on conflict (user_id) do update set shown = :shown",
            new MapSqlParameterSource("me", me).addValue("shown", shown));
        return of(me, me);
    }

    private boolean shown(UUID person) {
        return jdbc.queryForList("select shown from goals.badge_settings where user_id = :p", new MapSqlParameterSource("p", person),
            Boolean.class).stream().findFirst().orElse(true);
    }
}
