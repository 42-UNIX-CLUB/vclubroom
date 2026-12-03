package pt.vclubroom.community.application;

import java.util.UUID;

/** A community topic (E32-S01). */
public record TopicView(UUID id, String slug, String name, String description) {
}
