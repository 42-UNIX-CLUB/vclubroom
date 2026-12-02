import { toast } from "sonner";
import { Switch } from "@/shared/ui/switch";
import { useActivitySharing, useSaveActivitySharing } from "./api";

/** Settings › Friends (E30-S01): whether my friends see what I do in their feed. */
export function ActivitySharingForm() {
  const { data } = useActivitySharing();
  const save = useSaveActivitySharing();
  return (
    <div className="max-w-lg space-y-2">
      <label className="flex items-center justify-between gap-4 text-sm">
        <span>Share my activity with friends</span>
        <Switch aria-label="Share my activity with friends" checked={data?.shareWithFriends ?? true} disabled={!data || save.isPending}
                onCheckedChange={(on) => save.mutate(on, { onError: (e) => toast.error(e.message) })} />
      </label>
      <p className="text-sm text-muted-foreground">
        Your friends see in their feed when you join a club, and your posts and events in public spaces. Members of your clubs see your posts there either way.
      </p>
    </div>
  );
}
