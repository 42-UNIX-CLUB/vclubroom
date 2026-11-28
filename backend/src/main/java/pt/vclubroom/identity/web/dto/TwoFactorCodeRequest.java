package pt.vclubroom.identity.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A 6-digit code from the authenticator app (E23). */
public record TwoFactorCodeRequest(@NotBlank @Size(max = 16) String code) {
}
