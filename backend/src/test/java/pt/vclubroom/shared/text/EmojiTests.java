package pt.vclubroom.shared.text;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** E32-S04: one emoji, whatever its shape, and nothing else. */
class EmojiTests {

    @Test
    void oneEmojiOfAnyShapeCounts() {
        assertThat(Emoji.isSingle("👍")).isTrue();
        assertThat(Emoji.isSingle("❤️")).isTrue();                                  // with a variation selector
        assertThat(Emoji.isSingle("👍🏽")).isTrue();                                  // a skin tone
        assertThat(Emoji.isSingle("👩‍💻")).isTrue();                                  // a ZWJ sequence
        assertThat(Emoji.isSingle("👨‍👩‍👧‍👦")).isTrue();                                 // a family
        assertThat(Emoji.isSingle("🇵🇹")).isTrue();                                  // a flag
        assertThat(Emoji.isSingle("1️⃣")).isTrue();                                  // a keycap
    }

    @Test
    void textAndSeveralEmojiDont() {
        assertThat(Emoji.isSingle(null)).isFalse();
        assertThat(Emoji.isSingle("")).isFalse();
        assertThat(Emoji.isSingle("a")).isFalse();
        assertThat(Emoji.isSingle("1")).isFalse();
        assertThat(Emoji.isSingle("#")).isFalse();
        assertThat(Emoji.isSingle("é")).isFalse();
        assertThat(Emoji.isSingle("👍👍")).isFalse();
        assertThat(Emoji.isSingle("👍 ")).isFalse();
        assertThat(Emoji.isSingle("thumbs_up")).isFalse();
    }
}
