package pt.vclubroom.identity.api;

import java.util.UUID;

/**
 * A claim another module adds to ID tokens when its scope was consented to (E31-S02), e.g. membership's "clubs" for
 * "clubs:roles". Identity stays independent of them: it calls every bean of this type.
 */
public interface SignInClaims {

    /** The scope that must have been granted, e.g. "clubs:roles". */
    String scope();

    /** The claim's name in the ID token, e.g. "clubs". */
    String claim();

    /**
     * The claim's value for this person. Only JSON-like values the authorization's stored claims can read back:
     * strings, booleans, numbers, java.util.ArrayList and java.util.LinkedHashMap.
     */
    Object valueFor(UUID userId);
}
