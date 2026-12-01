package pt.vclubroom.social.application;

import java.util.List;

/** Settings › Friends (E26-S01): requests waiting on me, and mine waiting on others (declined ones too, silently). */
public record FriendRequestsView(List<FriendRequestView> received, List<FriendRequestView> sent) {
}
