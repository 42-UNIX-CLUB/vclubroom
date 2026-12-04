package pt.vclubroom.shared.merge;

import java.util.List;

/**
 * One line of a merge summary: a key the admin screen words ("POSTS"), how many moved, and, for some keys, the names
 * involved (the clubs both accounts were in).
 */
public record MergeCount(String key, int count, List<String> names) {

    public static MergeCount of(String key, int count) {
        return new MergeCount(key, count, List.of());
    }
}
