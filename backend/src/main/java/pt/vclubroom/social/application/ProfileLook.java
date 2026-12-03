package pt.vclubroom.social.application;

import java.util.List;
import java.util.UUID;

/**
 * How a profile looks (E32-S09): a banner, an accent from the fixed palette (ACCENTS) and up to 5 links. For a viewer
 * across a block, all empty.
 */
public record ProfileLook(UUID bannerMediaId, String bannerUrl, String accent, List<Link> links) {

    public record Link(String label, String url) { }

    /** Colours the app shows with enough contrast in light and dark themes (frontend features/profiles/accents.ts). */
    public static final List<String> ACCENTS = List.of("duck", "signal", "violet", "pink", "coral", "teal", "green", "slate");   // slate: the default

    static ProfileLook empty() {
        return new ProfileLook(null, null, null, List.of());
    }
}
