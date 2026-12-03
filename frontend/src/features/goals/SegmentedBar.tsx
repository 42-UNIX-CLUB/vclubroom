import { cn } from "@/shared/lib/utils";

/**
 * Progress as one block per item, filled ones first (E36-S01): "3 of 5" without a percentage. Shown next to visible
 * text, so it's hidden from screen readers (the text says it).
 */
export function SegmentedBar({ done, total, className }: { done: number; total: number; className?: string }) {
  return (
    <span aria-hidden="true" className={cn("inline-flex gap-0.5", className)}>
      {Array.from({ length: total }, (_, i) => (
        <span key={i} className={cn("h-2.5 w-3.5 rounded-[2px]", i < done ? "bg-amber-400" : "bg-muted ring-1 ring-border ring-inset")} />
      ))}
    </span>
  );
}
