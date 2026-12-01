package pt.vclubroom.forum.api;

import java.util.Optional;
import java.util.UUID;

/** Where a post or comment lives and who wrote it, for modules that point at forum content (reports, E25-S02). */
public interface ForumContent {

    /** link: the app's route to it (/posts/<id>). deleted: true when it was removed since. */
    record ContentRef(UUID clubId, UUID channelId, UUID authorId, String excerpt, String link, boolean deleted) { }

    Optional<ContentRef> post(UUID postId);

    Optional<ContentRef> comment(UUID commentId);
}
