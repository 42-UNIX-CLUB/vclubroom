package pt.vclubroom.identity.domain;

import java.util.List;

/**
 * Normalised subset of GET https://api.intra.42.fr/v2/me. active (E28-S02, OIDC's ft_active): whether a cursus is still
 * running for them (not ended, not blackholed); staff count as active; null when 42 sent no cursus at all.
 */
public record FortyTwoProfile(long ftId,
                              String login,
                              String email,
                              String displayName,
                              String avatarUrl,
                              Integer poolYear,
                              String poolMonth,
                              boolean alumni,
                              boolean staff,
                              List<String> campusNames,
                              List<String> cursusSlugs,
                              Boolean active) {

    /** Without the cursus state (tests and older callers): unknown. */
    public FortyTwoProfile(long ftId, String login, String email, String displayName, String avatarUrl, Integer poolYear,
                           String poolMonth, boolean alumni, boolean staff, List<String> campusNames, List<String> cursusSlugs) {
        this(ftId, login, email, displayName, avatarUrl, poolYear, poolMonth, alumni, staff, campusNames, cursusSlugs, null);
    }
}
