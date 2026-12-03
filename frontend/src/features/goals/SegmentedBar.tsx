import { cn } from "@/shared/lib/utils";

/**
 * Progress as one block per item (E36-S01, E34-S08 look): done blocks are duck yellow with a gold edge, the next one
 * is striped, the rest hollow, so filled versus hollow carries the meaning, not colour alone. "3 of 5" without a
 * percentage. Shown next to visible text, so it's hidden from screen readers (the text says it). Past 12 items the
 * blocks get too small to read: the text alone says it.
 */
export function SegmentedBar({ done, total, className }: { done: number; total: number; className?: string }) {
  if (total > 12) return null;
  return (
    <span aria-hidden="true" className={cn("inline-flex gap-1", className)}>
      {Array.from({ length: total }, (_, i) => (
        <span key={i} data-state={i < done ? "done" : i === done ? "next" : "todo"}
              className={cn("h-3 w-4 rounded-[2px]",
                i < done && "bg-duck ring-1 ring-accent-duck ring-inset",
                i === done && "ring-1 ring-accent-duck ring-inset [background-image:repeating-linear-gradient(135deg,var(--color-duck)_0_2px,transparent_2px_4px)]",
                i > done && "ring-1 ring-input ring-inset")} />
      ))}
    </span>
  );
}
