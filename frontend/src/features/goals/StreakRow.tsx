import { cn } from "@/shared/lib/utils";
import type { Goal } from "./api";

const TEXT = { DONE: "done", NAPPED: "napped", MISSED: "missed", OPEN: "still open" } as const;

/**
 * The last 14 days (or 8 weeks) of a challenge as footprints (E36-S02): done, a duck nap, missed, or today still open.
 * data-mark lets the visual design restyle each state; the text equivalent is beside it.
 */
export function StreakRow({ challenge }: { challenge: NonNullable<Goal["challenge"]> }) {
  const recent = challenge.recent ?? [];
  const summary = `${challenge.currentStreak ?? 0}-period streak, longest ${challenge.longestStreak ?? 0}`;
  return (
    <div className="flex flex-wrap items-center gap-2 text-xs text-muted-foreground">
      <ol aria-label={`Recent: ${recent.map((d) => `${d.period} ${TEXT[d.mark ?? "MISSED"]}`).join(", ")}`} className="flex gap-0.5">
        {recent.map((d) => (
          <li key={d.period} data-mark={d.mark} title={`${d.period}: ${TEXT[d.mark ?? "MISSED"]}`}
              className={cn("flex size-4 items-center justify-center rounded-[3px] text-[9px] leading-none",
                d.mark === "DONE" && "bg-amber-400",
                d.mark === "NAPPED" && "bg-sky-300/60 text-sky-900",
                d.mark === "MISSED" && "ring-1 ring-border ring-inset",
                d.mark === "OPEN" && "ring-1 ring-amber-400 ring-inset")}>
            {d.mark === "NAPPED" ? "z" : ""}
          </li>
        ))}
      </ol>
      <span>🔥 {challenge.currentStreak ?? 0} · longest {challenge.longestStreak ?? 0}</span>
      <span className="sr-only">{summary}</span>
    </div>
  );
}
