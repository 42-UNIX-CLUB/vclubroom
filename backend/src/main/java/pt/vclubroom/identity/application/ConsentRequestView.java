package pt.vclubroom.identity.application;

import java.util.List;

/**
 * What the consent page shows (E20-S05): the app, who made it, the scopes it asks for and those already granted.
 * verified (U-23): admins checked the app (formerly "trusted"; the platform's own clients too). fortyTwoLogin: mine,
 * shown inline where an app asks for it, so I see exactly what I share.
 */
public record ConsentRequestView(String clientId, String name, String description, String homepageUrl, String ownerName,
                                 List<String> scopes, List<String> granted, boolean verified, String fortyTwoLogin) {
}
