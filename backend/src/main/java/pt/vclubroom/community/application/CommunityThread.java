package pt.vclubroom.community.application;

import java.util.List;

/** A post and its replies, oldest first (E32-S01). */
public record CommunityThread(CommunityPostView post, List<CommunityPostView> replies) {
}
