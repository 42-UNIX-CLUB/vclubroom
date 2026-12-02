package pt.vclubroom.social.application;

import java.time.Instant;
import java.util.List;

/** A page of my feed (E30-S02), newest first; nextBefore: ask with before=it for the next page (null: no more). */
public record FeedPage(List<FeedItem> items, Instant nextBefore) {
}
