import { api } from "@/shared/api/client";

/** E40-S01: I'm typing in this chat channel (the composer sends it at most every 3 s). Failures don't matter. */
export function sendChatTyping(channelId: string) {
  void api.POST("/api/channels/{channelId}/typing", { params: { path: { channelId } } }).catch(() => undefined);
}
