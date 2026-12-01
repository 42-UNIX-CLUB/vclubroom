import type { Conversation } from "./api";

/** A conversation's name: its title, or the other people's names (E27-S02). */
export function conversationName(conversation: Conversation | undefined): string {
  if (!conversation) return "";
  if (conversation.title) return conversation.title;
  const names = (conversation.people ?? []).map((p) => p.displayName || p.login || "").filter(Boolean);
  return names.length ? names.join(", ") : "Nobody else here";
}
