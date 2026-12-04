package pt.vclubroom.media.api;

import java.util.UUID;

/**
 * url: public URL (public purposes) or presigned GET valid for app.media.download-url-ttl (private ones). name: the
 * uploaded file's name, for alt text and downloads (E38-S02 review).
 */
public record MediaView(UUID id, MediaKind kind, String contentType, long sizeBytes, String url, String name) {
}
