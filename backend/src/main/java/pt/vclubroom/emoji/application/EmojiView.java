package pt.vclubroom.emoji.application;

import java.util.UUID;

/**
 * A custom emoji (E39): its :name:, the image, and for animated ones a still first frame (poster) shown when motion is
 * reduced or animation is off. clubId null: the Community's. addedBy and addedAt: only for whoever manages the set
 * (design review: "why is this emoji here?"), null for everyone else.
 */
public record EmojiView(UUID id, UUID clubId, String name, String url, String posterUrl, boolean animated,
                        pt.vclubroom.identity.api.UserSummary addedBy, java.time.Instant addedAt) {
}
