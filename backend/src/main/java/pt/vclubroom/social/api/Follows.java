package pt.vclubroom.social.api;

import java.util.Set;
import java.util.UUID;

/** Who follows whom (E32-S07), for the community's Following filter. */
public interface Follows {

    Set<UUID> followeesOf(UUID follower);
}
