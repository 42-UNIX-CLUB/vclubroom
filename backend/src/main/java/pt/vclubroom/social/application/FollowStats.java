package pt.vclubroom.social.application;

/** Someone's follower and following counts, and whether I follow them (E32-S07). */
public record FollowStats(long followers, long following, boolean followedByMe) {
}
