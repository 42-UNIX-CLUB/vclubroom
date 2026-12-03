import { toast } from "sonner";
import { cn } from "@/shared/lib/utils";
import { useCheckIn } from "./api";

/** One-tap check-in for a challenge (E36-S02), undone with a second tap the same club day. */
export function CheckInButton({ goalId, checkedIn, title, className }: { goalId: string; checkedIn: boolean; title?: string; className?: string }) {
  const checkIn = useCheckIn();
  return (
    <button type="button" aria-pressed={checkedIn} disabled={checkIn.isPending}
            aria-label={checkedIn ? `Undo today's check-in${title ? ` for ${title}` : ""}` : `Check in${title ? ` to ${title}` : ""}`}
            onClick={() => checkIn.mutate({ goalId, done: !checkedIn }, {
              onSuccess: () => { if (!checkedIn) toast.success("Checked in. The duck is proud."); },
              onError: (e) => toast.error(e.message),
            })}
            className={cn("min-h-11 rounded-lg px-3 text-sm font-medium",
              checkedIn ? "border border-amber-400 text-foreground" : "bg-amber-400 text-black hover:bg-amber-300", className)}>
      {checkedIn ? "Checked in ✓" : "Check in"}
    </button>
  );
}
