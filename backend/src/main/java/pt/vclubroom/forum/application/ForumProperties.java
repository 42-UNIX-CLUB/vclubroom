package pt.vclubroom.forum.application;

import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * app.forum.reactions: code → emoji. Since E32-S04 any single emoji is a reaction; these are the quick picks shown
 * first, and their codes (the old fixed set, D-26) still work for older clients.
 */
@ConfigurationProperties("app.forum")
public record ForumProperties(Map<String, String> reactions) {

    /** The emoji a reaction stands for (an old code or the emoji itself), or null when it isn't one emoji. */
    public String toEmoji(String codeOrEmoji) {
        if (codeOrEmoji == null) {
            return null;
        }
        String legacy = reactions.get(codeOrEmoji);
        if (legacy != null) {
            return legacy;
        }
        return pt.vclubroom.shared.text.Emoji.isSingle(codeOrEmoji) || pt.vclubroom.emoji.api.EmojiCatalog.isToken(codeOrEmoji)
            ? codeOrEmoji : null;                                                             // E39-S02: or the club's :name:
    }
}
