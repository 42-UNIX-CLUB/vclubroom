package pt.vclubroom.social.application;

/**
 * Whether my friends see my activity in their feed (E30-S01); on by default. shareClosedClubJoins (U-20): whether they
 * also see me join clubs that need approval or an invite; off by default, and only for joins made while it's on.
 */
public record ActivitySharing(boolean shareWithFriends, Boolean shareClosedClubJoins) {

    public ActivitySharing(boolean shareWithFriends, boolean shareClosedClubJoins) {
        this(shareWithFriends, Boolean.valueOf(shareClosedClubJoins));
    }
}
