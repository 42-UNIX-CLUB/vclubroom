package pt.vclubroom.community.application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import pt.vclubroom.identity.api.UserSummary;
import pt.vclubroom.media.api.MediaView;

/**
 * A community post or reply (E32-S01). rootId: the thread's post (null for a post). A deleted one keeps its place in
 * a thread with deleted = true and no body, author or media; hidden: a moderator removed it (E32-S03). reactionCounts:
 * emoji → count, in the order they were first used; myReactions: mine (E32-S04).
 * repostOf: the post a repost shares (it has no text); quoteOf: the post it quotes, one level deep; repostCount and
 * repostedByMe (E32-S08).
 */
public record CommunityPostView(UUID id, TopicView topic, UserSummary author, String body, List<MediaView> media, UUID rootId,
                                UUID replyToId, int replyCount, Instant createdAt, boolean deleted, boolean mine, boolean hidden,
                                java.util.Map<String, Long> reactionCounts, List<String> myReactions,
                                CommunityPostView repostOf, CommunityPostView quoteOf, long repostCount, boolean repostedByMe) {
}
