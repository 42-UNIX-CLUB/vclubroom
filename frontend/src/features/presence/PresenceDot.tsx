import { cn } from "@/shared/lib/utils";
import type { Presence } from "./api";

const LOOK = {
  ONLINE: { label: "Online", className: "bg-emerald-500" },
  AWAY: { label: "Away", className: "bg-amber-400" },
  BUSY: { label: "Busy", className: "bg-rose-500" },
  OFFLINE: { label: "Offline", className: "bg-muted-foreground/40" },
} as const;

/** A coloured dot for someone's presence (E32-S06), with its name for screen readers and on hover. */
export function PresenceDot({ presence, className }: { presence?: Presence; className?: string }) {
  const look = LOOK[presence?.state ?? "OFFLINE"];
  return (
    <span role="img" aria-label={look.label} title={look.label}
          className={cn("inline-block size-2.5 shrink-0 rounded-full ring-2 ring-background", look.className, className)} />
  );
}

/** "📚 Exams", when someone has a custom status. */
export function CustomStatus({ presence, className }: { presence?: Presence; className?: string }) {
  if (!presence?.text && !presence?.emoji) return null;
  return <span className={cn("text-sm text-muted-foreground", className)}>{presence.emoji} {presence.text}</span>;
}

export function presenceLabel(presence?: Presence) {
  return LOOK[presence?.state ?? "OFFLINE"].label;
}
