package pt.vclubroom.identity.application;

/** What the authenticator app needs (E23-S01): the otpauth:// URI for the QR code, and the key to type by hand. */
public record TwoFactorSetup(String otpauthUri, String secret) {
}
