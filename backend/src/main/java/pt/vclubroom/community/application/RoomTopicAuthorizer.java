package pt.vclubroom.community.application;

import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import pt.vclubroom.realtime.spi.SubscriptionAuthorizer;
import pt.vclubroom.shared.security.Actor;

/** Realtime SPI (E32-S02): community rooms are open to everyone signed in, like the Community tab. */
@Component
class RoomTopicAuthorizer implements SubscriptionAuthorizer {

    private static final Pattern MESSAGES = Pattern.compile("^/topic/community/[0-9a-f-]{36}/messages$");

    @Override
    public boolean supports(String destination) {
        return MESSAGES.matcher(destination).matches();
    }

    @Override
    public boolean canSubscribe(Actor actor, String destination) {
        return actor != null && supports(destination);
    }
}
