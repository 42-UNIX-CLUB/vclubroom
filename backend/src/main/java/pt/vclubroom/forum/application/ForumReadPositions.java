package pt.vclubroom.forum.application;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.club.api.ClubCatalog;
import pt.vclubroom.space.api.ChannelType;
import pt.vclubroom.space.api.SpaceAccessPolicy;
import pt.vclubroom.shared.security.Actor;

/**
 * Unread markers for forum channels (E24-S02): when each person last opened each channel. Posts of the current era by
 * someone else after that are unread; before a first visit, the last 7 days count (forum can't see when someone
 * joined). Counts stop at 100: the app shows "99+".
 */
@Service
public class ForumReadPositions {

    public record ForumChannelUnread(UUID channelId, int unread) { }

    static final int CAP = 100;

    private static final String UNREAD = """
        select c.id as channel_id,
               (select count(*) from (
                    select 1 from forum.posts p
                    where p.channel_id = c.id and p.era = :era and p.status = 'PUBLISHED' and p.author_id <> :user
                      and p.created_at > coalesce(
                          (select r.read_at from forum.read_positions r where r.user_id = :user and r.channel_id = c.id),
                          now() - interval '7 days')
                    limit :cap) unread_posts) as unread
        from unnest(cast(:ids as uuid[])) as c(id)
        """;

    private static final String MARK_READ = """
        insert into forum.read_positions (user_id, channel_id, read_at) values (:user, :channel, now())
        on conflict (user_id, channel_id) do update set read_at = greatest(forum.read_positions.read_at, excluded.read_at)
        """;

    private final NamedParameterJdbcTemplate jdbc;
    private final SpaceAccessPolicy access;
    private final ClubCatalog clubs;

    ForumReadPositions(NamedParameterJdbcTemplate jdbc, SpaceAccessPolicy access, ClubCatalog clubs) {
        this.jdbc = jdbc;
        this.access = access;
        this.clubs = clubs;
    }

    /** Opening a channel: everything in it so far is read. Never moves backwards. */
    @Transactional
    public void markRead(Actor actor, UUID channelId) {
        access.forChannel(channelId, actor).requireType(ChannelType.FORUM).requireRead();
        jdbc.update(MARK_READ, new MapSqlParameterSource("user", actor.userId()).addValue("channel", channelId));
    }

    /** Every forum channel of the club the actor can read, with its unread count (0 included). */
    @Transactional(readOnly = true)
    public List<ForumChannelUnread> unread(Actor actor, UUID clubId) {
        Set<UUID> readable = access.readableChannels(clubId, actor, ChannelType.FORUM);
        if (readable.isEmpty()) {
            return List.of();
        }
        int era = clubs.require(clubId).currentEra();
        Map<UUID, Integer> counts = new HashMap<>();
        jdbc.query(UNREAD, new MapSqlParameterSource("era", era).addValue("user", actor.userId()).addValue("cap", CAP)
                .addValue("ids", "{" + String.join(",", readable.stream().map(UUID::toString).toList()) + "}"),
            rs -> { counts.put(rs.getObject("channel_id", UUID.class), rs.getInt("unread")); });
        return readable.stream().map(id -> new ForumChannelUnread(id, counts.getOrDefault(id, 0))).toList();
    }
}
