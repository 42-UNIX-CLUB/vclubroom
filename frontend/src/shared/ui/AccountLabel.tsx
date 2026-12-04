import { cn } from "cn";

export type AccountLabelValue = "STAFF" | "ALUMNI" | "GUEST" | "PARTNER";

const NAMES: Record<AccountLabelValue, string> = { STAFF: "Staff", ALUMNI: "Alumni", GUEST: "Guest", PARTNER: "Partner" };

/** U-16: the small label after someone's name (Staff, Alumni, Guest, Partner); nothing for students. */
export function AccountLabel({ label, className }: { label?: AccountLabelValue | null; className?: string }) {
  if (!label) return null;
  return (
    <span className={cn("ml-1 inline-flex items-center rounded-sm border px-1 text-[0.65rem] font-medium uppercase tracking-wide text-muted-foreground align-middle", className)}>
      {NAMES[label]}
    </span>
  );
}
