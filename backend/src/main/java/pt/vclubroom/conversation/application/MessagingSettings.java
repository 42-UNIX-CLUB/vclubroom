package pt.vclubroom.conversation.application;

/** Who may message me besides my friends (E27-S01): fromClubMembers adds members of clubs we share. */
public record MessagingSettings(boolean fromClubMembers) {
}
