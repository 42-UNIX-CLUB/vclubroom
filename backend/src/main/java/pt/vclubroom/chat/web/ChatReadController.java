package pt.vclubroom.chat.web;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.chat.application.ChatReadPositions;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** Unread markers for chat channels (E24-S02). */
@RestController
class ChatReadController {

    private final ChatReadPositions reads;

    ChatReadController(ChatReadPositions reads) {
        this.reads = reads;
    }

    @PutMapping("/api/channels/{channelId}/messages/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void markChatChannelRead(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("channelId") UUID channelId) {
        reads.markRead(me.actor(), channelId);
    }

    @GetMapping("/api/clubs/{clubId}/chat-unread")
    List<ChatReadPositions.ChatChannelUnread> chatUnread(@AuthenticationPrincipal AuthenticatedUser me,
                                                        @PathVariable("clubId") UUID clubId) {
        return reads.unread(me.actor(), clubId);
    }
}
