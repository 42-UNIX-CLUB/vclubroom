package pt.vclubroom.identity.web.dto;

import pt.vclubroom.identity.api.PlatformRole;
import pt.vclubroom.identity.domain.UserStatus;

/** Any of them; what is left out stays as it is. expectedFortyTwoLogin: "" clears it (E37-S02).
 *  reason (U-21): required to disable someone or remove an admin. labelOverride: "" goes back to automatic (U-16). */
public record UpdateUserRequest(PlatformRole platformRole, UserStatus status, String expectedFortyTwoLogin, String reason, String labelOverride,
                                String fortyTwoLoginVisibility) {
}
