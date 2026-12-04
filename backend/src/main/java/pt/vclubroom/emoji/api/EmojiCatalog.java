package pt.vclubroom.emoji.api;

import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/** How other modules use custom emoji (E39-S02): check a :name: belongs to a set, and look one up for reports. */
public interface EmojiCatalog {

    /** A custom emoji as a reaction or in text: ":name:". */
    Pattern TOKEN = Pattern.compile(":([a-z0-9_]{2,32}):");

    /** Whether ":name:" is an emoji of that set (clubId null: the Community's). */
    boolean exists(UUID clubId, String token);

    /** An emoji, for reports: its set, who added it and its :name:. */
    Optional<EmojiRef> find(UUID emojiId);

    record EmojiRef(UUID id, UUID clubId, UUID addedBy, String name) { }

    /** Whether a reaction is a custom emoji token rather than a standard emoji. */
    static boolean isToken(String value) {
        return value != null && TOKEN.matcher(value).matches();
    }
}
