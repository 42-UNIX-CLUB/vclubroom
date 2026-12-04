package pt.vclubroom.conversation.application;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import pt.vclubroom.identity.api.UserSummary;

/**
 * E38-S03: a mention is stored in the text as {@code <@user-id>}, so it always shows the person's current name. Clients
 * turn what people pick after "@" into tokens; everywhere text leaves as plain text, tokens become "@name".
 */
final class Mentions {

    static final Pattern TOKEN = Pattern.compile("<@([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})>");

    private Mentions() { }

    /** The people a text mentions, in order, once each. */
    static Set<UUID> in(String text) {
        Set<UUID> ids = new LinkedHashSet<>();
        if (text == null) {
            return ids;
        }
        Matcher m = TOKEN.matcher(text);
        while (m.find()) {
            ids.add(UUID.fromString(m.group(1)));
        }
        return ids;
    }

    /** The text with each token as "@login" (or "@someone" for a person no longer known). */
    static String plain(String text, Map<UUID, UserSummary> people) {
        if (text == null) {
            return null;
        }
        return TOKEN.matcher(text).replaceAll(m -> {
            UserSummary who = people.get(UUID.fromString(m.group(1)));
            return Matcher.quoteReplacement("@" + (who == null ? "someone" : who.login()));
        });
    }
}
