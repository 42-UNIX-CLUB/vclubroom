package pt.vclubroom.community.application;

import java.util.List;

/** Room history, oldest first; nextBefore: ask with before=it for older messages (null: no more). */
public record RoomPage(List<RoomMessageView> items, Long nextBefore) {
}
