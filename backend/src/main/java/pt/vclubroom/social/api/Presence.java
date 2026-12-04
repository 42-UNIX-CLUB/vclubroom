package pt.vclubroom.social.api;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

/** What other modules need of presence (E32-S06). */
public interface Presence {

    /** Who among these chose Busy: their notifications aren't emailed meanwhile. */
    Set<UUID> busy(Collection<UUID> userIds);

    /** E40-S01: whether this person's typing may show: not when Invisible, nor with "Show when I'm typing" off. */
    boolean showsTyping(UUID userId);
}
