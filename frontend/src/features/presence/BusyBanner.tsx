import { toast } from "sonner";
import { Button } from "@/shared/ui/button";
import { useMyStatus, useSaveStatus } from "./api";

/**
 * While I'm Busy, where notifications live (Notifications, Settings › Notifications): what Busy does to email, and a
 * way out. Emails are skipped, not held: nothing is sent later, so the words say "aren't emailed".
 */
export function BusyBanner() {
  const { data: status } = useMyStatus();
  const save = useSaveStatus();
  if (status?.mode !== "BUSY") return null;
  return (
    <div role="status" className="flex flex-wrap items-center justify-between gap-3 rounded-xl bg-muted px-4 py-3 text-sm">
      <p><span className="font-semibold">You're Busy.</span> New notifications stay here and aren't emailed. Security alerts and support replies still are.</p>
      <Button variant="outline" size="sm" disabled={save.isPending}
              onClick={() => save.mutate({ ...status, mode: "AUTO" }, { onError: (e) => toast.error(e.message) })}>
        Turn off Busy
      </Button>
    </div>
  );
}
