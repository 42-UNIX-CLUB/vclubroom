package pt.vclubroom.identity.api;

/**
 * The label shown after someone's name (U-16). STAFF and ALUMNI come from 42; GUEST (the default) or PARTNER for local
 * accounts not linked to 42; students have none. An admin can override it.
 */
public enum AccountLabel {
    STAFF,
    ALUMNI,
    GUEST,
    PARTNER
}
