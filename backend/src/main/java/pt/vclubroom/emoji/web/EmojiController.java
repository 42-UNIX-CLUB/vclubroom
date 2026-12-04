package pt.vclubroom.emoji.web;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.emoji.application.EmojiService;
import pt.vclubroom.emoji.application.EmojiService.NewEmoji;
import pt.vclubroom.emoji.application.EmojiView;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** E39-S01: a club's emoji and the Community's. */
@RestController
class EmojiController {

    private final EmojiService emoji;

    EmojiController(EmojiService emoji) {
        this.emoji = emoji;
    }

    record EmojiSet(List<EmojiView> emoji, boolean canManage, int max) { }

    @GetMapping("/api/clubs/{clubId}/emoji")
    EmojiSet clubEmoji(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("clubId") UUID clubId) {
        return new EmojiSet(emoji.list(me.actor(), clubId), emoji.canManage(me.actor(), clubId), EmojiService.MAX_PER_SET);
    }

    @PostMapping("/api/clubs/{clubId}/emoji")
    @ResponseStatus(HttpStatus.CREATED)
    EmojiView addClubEmoji(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("clubId") UUID clubId, @RequestBody NewEmoji request) {
        return emoji.add(me.actor(), clubId, request);
    }

    @GetMapping("/api/community/emoji")
    EmojiSet communityEmoji(@AuthenticationPrincipal AuthenticatedUser me) {
        return new EmojiSet(emoji.list(me.actor(), null), emoji.canManage(me.actor(), null), EmojiService.MAX_PER_SET);
    }

    @PostMapping("/api/community/emoji")
    @ResponseStatus(HttpStatus.CREATED)
    EmojiView addCommunityEmoji(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody NewEmoji request) {
        return emoji.add(me.actor(), null, request);
    }

    @DeleteMapping("/api/emoji/{emojiId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeEmoji(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("emojiId") UUID emojiId) {
        emoji.remove(me.actor(), emojiId);
    }
}
