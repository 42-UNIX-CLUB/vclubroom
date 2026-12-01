package pt.vclubroom.identity.web;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.identity.application.BlockService;
import pt.vclubroom.identity.application.BlockedPerson;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** /api/me/blocks (E25-S01): the people I blocked. From the app only, like the other safety settings (ApiScopes). */
@RestController
@RequestMapping("/api/me/blocks")
class BlockController {

    private final BlockService blocks;

    BlockController(BlockService blocks) {
        this.blocks = blocks;
    }

    @GetMapping
    List<BlockedPerson> listBlocks(@AuthenticationPrincipal AuthenticatedUser me) {
        return blocks.list(me.userId());
    }

    @PutMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void block(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("userId") UUID userId) {
        blocks.block(me.userId(), userId);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void unblock(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("userId") UUID userId) {
        blocks.unblock(me.userId(), userId);
    }
}
