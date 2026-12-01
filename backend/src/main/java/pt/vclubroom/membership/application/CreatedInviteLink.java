package pt.vclubroom.membership.application;

/** A new invite link: its path in the app (/invite/<token>), shown this once, and its details. */
public record CreatedInviteLink(String path, InviteLinkView details) {
}
