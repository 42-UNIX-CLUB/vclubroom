package pt.vclubroom.identity.domain;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Clubroom names (U-15): 3 to 30 lowercase letters, digits, dots and underscores, starting and ending with a letter or
 * digit, never two dots in a row; a few words are reserved for the app's own pages.
 */
public final class HandleRules {

    private static final Pattern VALID = Pattern.compile("[a-z0-9](?:[a-z0-9._]{1,28})[a-z0-9]");
    public static final Set<String> RESERVED = Set.of("admin", "support", "settings", "clubs", "community", "calendar",
        "messages", "me", "api", "login", "help", "about", "u", "c");

    private HandleRules() {
    }

    public static String normalize(String raw) {
        return raw == null ? "" : raw.strip().toLowerCase(Locale.ROOT);
    }

    public static boolean wellFormed(String handle) {
        return VALID.matcher(handle).matches() && !handle.contains("..");
    }

    /**
     * What a generated name starts from: the display name with accents folded (João → joao), anything else turned into
     * single dots, trimmed to 28 so a number still fits. Empty when nothing usable is left.
     */
    public static String base(String displayName) {
        String folded = Normalizer.normalize(displayName == null ? "" : displayName, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        String dotted = folded.replaceAll("[^a-z0-9]+", ".").replaceAll("^\\.+|\\.+$", "");
        if (dotted.length() > 28) {
            dotted = dotted.substring(0, 28).replaceAll("\\.+$", "");
        }
        return dotted;
    }
}
