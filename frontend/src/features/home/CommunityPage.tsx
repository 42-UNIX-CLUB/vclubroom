import { CommunityTab } from "@/features/community";
import { CustomEmojiProvider } from "@/features/emoji";
import { PageHeader } from "@/shared/ui/PageHeader";

/** `/community` (U-07): everyone on Virtual Clubroom, beyond your clubs. A main tab of its own. */
export function CommunityPage() {
  return (
    <>
      <PageHeader title="Community" description="Everyone on Virtual Clubroom: post, reply and meet people beyond your clubs." />
      <CustomEmojiProvider clubId={null} label="Community"><CommunityTab /></CustomEmojiProvider>
    </>
  );
}
