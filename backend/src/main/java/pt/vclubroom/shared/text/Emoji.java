package pt.vclubroom.shared.text;

import java.text.BreakIterator;

/** Reactions with any emoji (E32-S04): what counts as one emoji. */
public final class Emoji {

    /** The stored value's limit (UTF-16 units): long enough for family and flag sequences. */
    public static final int MAX_LENGTH = 32;

    private Emoji() {
    }

    /**
     * Exactly one user-perceived character (an extended grapheme cluster, so ZWJ sequences, skin tones, flags and
     * keycaps count as one) that is an emoji: plain ASCII letters, digits or punctuation alone never are.
     */
    public static boolean isSingle(String value) {
        if (value == null || value.isEmpty() || value.length() > MAX_LENGTH) {
            return false;
        }
        BreakIterator graphemes = BreakIterator.getCharacterInstance();
        graphemes.setText(value);
        graphemes.first();
        if (graphemes.next() != value.length()) {
            return false;                                                  // more than one character
        }
        boolean keycap = value.indexOf('⃣') >= 0;
        return value.codePoints().anyMatch(cp -> cp >= 0x80 && (Character.isEmoji(cp) || Character.isExtendedPictographic(cp)
            || (cp >= 0x1F1E6 && cp <= 0x1F1FF))) || keycap;
    }
}
