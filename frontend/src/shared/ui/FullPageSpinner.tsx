import { Duck } from "./Duck";

/** Shown while a page or the current user is loading: the duck hops (stepped, still under reduced motion). */
export function FullPageSpinner() {
  return (
    <div className="flex min-h-[50vh] flex-col items-center justify-center gap-2" role="status">
      <Duck pose="idle" size={60} className="animate-bounce [animation-timing-function:steps(4,end)]" />
      <span className="font-mono text-xs text-muted-foreground">Loading…</span>
    </div>
  );
}
