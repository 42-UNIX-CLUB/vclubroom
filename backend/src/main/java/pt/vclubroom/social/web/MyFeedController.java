package pt.vclubroom.social.web;

import java.time.Instant;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.shared.security.AuthenticatedUser;
import pt.vclubroom.social.application.FeedPage;
import pt.vclubroom.social.application.FeedService;

/** /api/me/feed (E30-S02): my feed, a page of 30 at a time. From the app only (ApiScopes). */
@RestController
class MyFeedController {

    private final FeedService feed;

    MyFeedController(FeedService feed) {
        this.feed = feed;
    }

    @GetMapping("/api/me/feed")
    FeedPage myFeed(@AuthenticationPrincipal AuthenticatedUser me, @RequestParam(name = "before", required = false) Instant before) {
        return feed.feed(me.userId(), before);
    }
}
