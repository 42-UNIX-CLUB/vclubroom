package pt.vclubroom.space.application;

import java.util.UUID;
import pt.vclubroom.space.api.ChannelType;

/** One row of "Busy now" (E34-S04): a channel I can read, with what happened there in the last hour. */
public record BusyChannel(UUID channelId, UUID spaceId, String spaceSlug, String spaceName, String channelSlug, String name,
                          ChannelType kind, int messagesLastHour, int peopleLastHour) {
}
