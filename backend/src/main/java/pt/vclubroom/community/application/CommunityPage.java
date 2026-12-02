package pt.vclubroom.community.application;

import java.time.Instant;
import java.util.List;

/** A page of community posts, newest first; nextBefore: ask with before=it for the next page (null: no more). */
public record CommunityPage(List<CommunityPostView> items, Instant nextBefore) {
}
