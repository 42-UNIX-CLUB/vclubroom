package pt.vclubroom.social.application;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.identity.api.Blocks;
import pt.vclubroom.identity.api.UserDirectory;
import pt.vclubroom.shared.error.InvalidRequestException;
import pt.vclubroom.shared.error.NotFoundException;
import pt.vclubroom.social.api.Follows;

/**
 * Followers (E32-S07): follow anyone without being friends; friends stay as they are (messages, the For you feed). A
 * block in either direction prevents following, and blocking ends follows both ways (BlockListener).
 */
@Service
public class FollowService implements Follows {

    private final NamedParameterJdbcTemplate jdbc;
    private final Blocks blocks;
    private final UserDirectory users;
    private final Clock clock;

    FollowService(NamedParameterJdbcTemplate jdbc, Blocks blocks, UserDirectory users, Clock clock) {
        this.jdbc = jdbc;
        this.blocks = blocks;
        this.users = users;
        this.clock = clock;
    }

    @Transactional
    public FollowStats follow(UUID me, UUID them) {
        if (me.equals(them)) {
            throw new InvalidRequestException("CANNOT_FOLLOW_YOURSELF", "You can't follow yourself.");
        }
        if (users.findById(them).isEmpty() || blocks.eitherBlocked(me, them)) {
            throw new NotFoundException("USER_NOT_FOUND", "User not found");
        }
        jdbc.update("insert into social.follows (follower_id, followee_id, created_at) values (:me, :them, :at) on conflict do nothing",
            new MapSqlParameterSource("me", me).addValue("them", them).addValue("at", Timestamp.from(clock.instant())));
        return stats(me, them);
    }

    @Transactional
    public FollowStats unfollow(UUID me, UUID them) {
        jdbc.update("delete from social.follows where follower_id = :me and followee_id = :them",
            new MapSqlParameterSource("me", me).addValue("them", them));
        return stats(me, them);
    }

    @Transactional(readOnly = true)
    public FollowStats stats(UUID me, UUID them) {
        var p = new MapSqlParameterSource("me", me).addValue("them", them);
        return jdbc.queryForObject("""
            select (select count(*) from social.follows where followee_id = :them) as followers,
                   (select count(*) from social.follows where follower_id = :them) as following,
                   exists (select 1 from social.follows where follower_id = :me and followee_id = :them) as mine""", p,
            (rs, n) -> new FollowStats(rs.getLong("followers"), rs.getLong("following"), rs.getBoolean("mine")));
    }

    /** Blocking ends follows both ways, silently. */
    @Transactional
    public void separate(UUID a, UUID b) {
        jdbc.update("delete from social.follows where (follower_id = :a and followee_id = :b) or (follower_id = :b and followee_id = :a)",
            new MapSqlParameterSource("a", a).addValue("b", b));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<UUID> followeesOf(UUID follower) {
        return Set.copyOf(jdbc.queryForList("select followee_id from social.follows where follower_id = :me",
            new MapSqlParameterSource("me", follower), UUID.class));
    }
}
