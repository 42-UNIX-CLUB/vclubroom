package pt.vclubroom.chat.application;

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

/** Chat's share of "Busy now" (E34-S04): messages in each channel since a moment, and their authors. */
@Component
class ChatChannelActivity implements ChannelActivitySource {

    private final NamedParameterJdbcTemplate jdbc;

    ChatChannelActivity(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public ChannelType type() {
        return ChannelType.CHAT;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, Activity> since(Collection<UUID> channelIds, Instant since) {
        Map<UUID, Activity> result = new HashMap<>();
        if (channelIds.isEmpty()) {
            return result;
        }
        jdbc.query("""
            select channel_id, count(*) as items, count(distinct author_id) as people from chat.messages
            where channel_id in (:ids) and created_at > :since and deleted_at is null group by channel_id""",
            new MapSqlParameterSource("ids", channelIds).addValue("since", Timestamp.from(since)),
            rs -> { result.put(rs.getObject("channel_id", UUID.class), new Activity(rs.getInt("items"), rs.getInt("people"))); });
        return result;
    }
}
