import { FlameIcon } from "lucide-react";

/** A current streak as an icon and a number (no emoji in interface text), with words for screen readers. */
export function StreakCount({ value }: { value?: number }) {
  return (
    <span className="inline-flex items-center gap-0.5 tabular-nums">
      <FlameIcon aria-hidden="true" className="size-3.5" />{value ?? 0}<span className="sr-only"> in a row</span>
    </span>
  );
}
