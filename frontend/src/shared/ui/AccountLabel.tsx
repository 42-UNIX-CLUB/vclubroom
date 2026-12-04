import { cn } from "@/shared/lib/utils";

export type AccountLabelValue = "STAFF" | "ALUMNI" | "GUEST" | "PARTNER";

const NAMES: Record<AccountLabelValue, string> = { STAFF: "Staff", ALUMNI: "Alumni", GUEST: "Guest", PARTNER: "Partner" };

/**
 * U-16: the small label after someone's name (Staff, Alumni, Guest, Partner); nothing for students, who are most
 * people. Quiet mono meta in sentence case, never tracked capitals; screen readers hear "Ana Lopes, Guest".
 */
export function AccountLabel({ label, className }: { label?: AccountLabelValue | null; className?: string }) {
  if (!label) return null;
  return (
    <span className={cn("ml-1.5 inline-flex items-center rounded-[4px] border border-input px-1.5 align-middle font-mono text-xs leading-5 font-normal text-muted-foreground", className)}>
      <span className="sr-only">, </span>{NAMES[label]}
    </span>
  );
}
