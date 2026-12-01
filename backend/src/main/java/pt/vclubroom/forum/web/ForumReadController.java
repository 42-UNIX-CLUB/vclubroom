package pt.vclubroom.forum.web;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.forum.application.ForumReadPositions;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** Unread markers for forum channels (E24-S02). */
@RestController
class ForumReadController {

    private final ForumReadPositions reads;

    ForumReadController(ForumReadPositions reads) {
        this.reads = reads;
    }

    @PutMapping("/api/channels/{channelId}/posts/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void markForumChannelRead(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("channelId") UUID channelId) {
        reads.markRead(me.actor(), channelId);
    }

    @GetMapping("/api/clubs/{clubId}/forum-unread")
    List<ForumReadPositions.ForumChannelUnread> forumUnread(@AuthenticationPrincipal AuthenticatedUser me,
                                                        @PathVariable("clubId") UUID clubId) {
        return reads.unread(me.actor(), clubId);
    }
}
