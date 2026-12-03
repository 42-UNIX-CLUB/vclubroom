package pt.vclubroom.forum.application;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.space.api.ChannelType;
import pt.vclubroom.space.spi.ChannelActivitySource;

/** The forum's share of "Busy now" (E34-S04): new posts and comments in each channel since a moment, and their authors. */
@Component
class ForumChannelActivity implements ChannelActivitySource {

    private final NamedParameterJdbcTemplate jdbc;

    ForumChannelActivity(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public ChannelType type() {
        return ChannelType.FORUM;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, Activity> since(Collection<UUID> channelIds, Instant since) {
        Map<UUID, Activity> result = new HashMap<>();
        if (channelIds.isEmpty()) {
            return result;
        }
        jdbc.query("""
            select channel_id, count(*) as items, count(distinct author_id) as people from (
                select p.channel_id, p.author_id from forum.posts p
                where p.channel_id in (:ids) and p.created_at > :since and p.status = 'PUBLISHED'
                union all
                select p.channel_id, c.author_id from forum.comments c join forum.posts p on p.id = c.post_id
                where p.channel_id in (:ids) and c.created_at > :since and c.deleted_at is null and p.status = 'PUBLISHED'
            ) activity group by channel_id""",
            new MapSqlParameterSource("ids", channelIds).addValue("since", Timestamp.from(since)),
            rs -> { result.put(rs.getObject("channel_id", UUID.class), new Activity(rs.getInt("items"), rs.getInt("people"))); });
        return result;
    }
}
