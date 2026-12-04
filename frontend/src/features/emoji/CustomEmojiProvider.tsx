import type { ReactNode } from "react";
import { ReportButton } from "@/features/reports";
import { CustomEmojiContext } from "@/shared/ui/customEmoji";
import { useEmojiSet } from "./api";

/**
 * Gives the content inside a place its custom emoji (E39-S02): a club's for its members (clubId), or the Community's
 * (clubId null). Emoji in text and reactions draw from it; each emoji's card has Report (to the club's moderators, or
 * the Community's emoji to admins).
 */
export function CustomEmojiProvider({ clubId, label, iconUrl, enabled = true, children }: {
  clubId: string | null; label: string; iconUrl?: string; enabled?: boolean; children: ReactNode;
}) {
  const { data } = useEmojiSet(enabled ? clubId : "");
  const items = (data?.emoji ?? []).filter((e) => e.id && e.name && e.url)
    .map((e) => ({ id: e.id!, name: e.name!, url: e.url!, posterUrl: e.posterUrl, animated: e.animated }));
  return (
    <CustomEmojiContext value={enabled ? {
      key: clubId ?? "community", label, iconUrl, items,
      report: (item) => <ReportButton targetType="EMOJI" targetId={item.id} toAdmins={clubId === null} />,
    } : null}>
      {children}
    </CustomEmojiContext>
  );
}
