package pt.vclubroom.notification.domain;

/** Every kind of notification, with its defaults (R-15): in-app on for all, email for what matters most. */
public enum NotificationType {
    CLUB_CREATION_SUBMITTED(true, false),
    CLUB_APPROVED(true, true),
    CLUB_REJECTED(true, true),
    CLUB_ARCHIVED(true, true),
    CLUB_REVIVAL_REQUESTED(true, false),
    CLUB_REVIVED(true, true),
    JOIN_REQUEST_RECEIVED(true, false),
    JOIN_REQUEST_DECIDED(true, true),
    OWNERSHIP_INVITATION_RECEIVED(true, true),
    OWNERSHIP_CHANGED(true, false),
    NEW_POST(true, false),
    NEW_COMMENT(true, false),
    NEW_REPLY(true, false),
    EVENT_SCHEDULED(true, false),
    EVENT_UPDATED(true, false),
    EVENT_CANCELLED(true, true),
    EVENT_REMINDER(true, true),
    SUPPORT_TICKET_RECEIVED(false, true),       // E17: about your own tickets, in support emails (EmailDispatchJob)
    SUPPORT_TICKET_REPLIED(true, true),
    SUPPORT_TICKET_UPDATED(true, false),
    SUPPORT_TICKET_CLOSED(true, true),
    ACCESS_TOKEN_EXPIRING(true, true),          // E20: a personal access token expires within a week
    TWO_FACTOR_RESET(true, true),               // E23: an administrator reset your second factor (not in the form)
    TWO_FACTOR_LOCKOUTS(true, true),            // #376, admins: an account's code checks locked 3 times in a day
    REPORT_RECEIVED(true, false),               // E25: a report for the club's moderators, or for admins
    REPORT_HANDLED(true, false),                // E25: a report you made was handled
    FRIEND_REQUEST_RECEIVED(true, false),       // E26: someone asks to be your friend
    FRIEND_REQUEST_ACCEPTED(true, false),       // E26: someone accepted your friend request
    NEW_DIRECT_MESSAGE(true, false),            // E27: once per conversation until read; never quotes the message
    COMMUNITY_CONTENT_REMOVED(true, false),
    GOAL_DUE_SOON(true, false);                 // E36-S02: an item of a goal you joined is due tomorrow     // E32-S03: a moderator removed your community post or message

    private final boolean defaultInApp;
    private final boolean defaultEmail;

    NotificationType(boolean defaultInApp, boolean defaultEmail) {
        this.defaultInApp = defaultInApp;
        this.defaultEmail = defaultEmail;
    }

    public boolean defaultInApp() { return defaultInApp; }
    public boolean defaultEmail() { return defaultEmail; }

    /** About one of your support tickets: sent as a support email, from its own address (E17-S03). */
    public boolean support() { return name().startsWith("SUPPORT_"); }
}
