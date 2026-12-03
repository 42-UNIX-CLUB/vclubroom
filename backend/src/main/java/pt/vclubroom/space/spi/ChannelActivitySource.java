package pt.vclubroom.space.spi;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import pt.vclubroom.space.api.ChannelType;

/**
 * How lively channels are (E34-S04, "Busy now" on the club Home). Chat and forum implement it for their channel type;
 * the space module asks, so it never depends on them.
 */
public interface ChannelActivitySource {

    /** Items (messages, or posts and comments) since a moment, and how many different people wrote them. */
    record Activity(int items, int people) { }

    ChannelType type();

    /** Only channels with any activity are in the result. */
    Map<UUID, Activity> since(Collection<UUID> channelIds, Instant since);
}
