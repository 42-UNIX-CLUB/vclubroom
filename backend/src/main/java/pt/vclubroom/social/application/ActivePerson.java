package pt.vclubroom.social.application;

import pt.vclubroom.identity.api.UserSummary;

/** Someone around now, for the People view (E32-S05). */
public record ActivePerson(UserSummary person, PresenceView presence) {
}
