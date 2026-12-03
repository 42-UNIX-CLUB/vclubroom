import { SmilePlusIcon } from "lucide-react";
import { lazy, Suspense, useEffect, useRef, useState } from "react";
import { cn } from "@/shared/lib/utils";

/** The full picker is big: it loads the first time someone opens it. */
const EmojiPicker = lazy(() => import("emoji-picker-react"));

/** Shown first in the picker (the old fixed set): one tap away. */
export const QUICK_REACTIONS = ["👍", "❤️", "😂", "🎉", "😮", "😢"];

/**
 * Reactions with any emoji (E32-S04): those used so far with their counts (mine highlighted; a click toggles mine), and
 * a button that opens quick picks plus the full emoji picker. Read-only targets only show the counts.
 */
export function ReactionBar({ counts, mine, onToggle, readOnly, quick = QUICK_REACTIONS }: {
  counts?: Record<string, number>;
  mine?: string[];
  onToggle: (emoji: string, add: boolean) => void;
  readOnly?: boolean;
  quick?: string[];
}) {
  const [open, setOpen] = useState(false);
  const [full, setFull] = useState(false);
  const panel = useRef<HTMLDivElement>(null);
  const myEmoji = new Set(mine);
  const used = Object.entries(counts ?? {}).filter(([, n]) => n > 0);

  useEffect(() => {
    if (!open) return;
    const close = (event: MouseEvent | KeyboardEvent) => {
      if (event instanceof KeyboardEvent ? event.key === "Escape" : !panel.current?.contains(event.target as Node)) {
        setOpen(false);
        setFull(false);
      }
    };
    document.addEventListener("mousedown", close);
    document.addEventListener("keydown", close);
    return () => {
      document.removeEventListener("mousedown", close);
      document.removeEventListener("keydown", close);
    };
  }, [open]);

  function pick(emoji: string) {
    onToggle(emoji, !myEmoji.has(emoji));
    setOpen(false);
    setFull(false);
  }

  if (readOnly && used.length === 0) return null;
  return (
    <div role="group" aria-label="Reactions" className="relative flex flex-wrap items-center gap-1">
      {used.map(([emoji, n]) => (
        <button key={emoji} type="button" aria-pressed={myEmoji.has(emoji)} aria-label={`${emoji} ${n}`} disabled={readOnly}
                onClick={() => onToggle(emoji, !myEmoji.has(emoji))}
                className={cn(
                  "inline-flex h-7 items-center gap-1 rounded-full border px-2 text-xs tabular-nums transition-colors outline-none enabled:hover:bg-muted focus-visible:ring-3 focus-visible:ring-ring/50",
                  myEmoji.has(emoji) && "border-primary/50 bg-primary/10",
                )}>
          <span aria-hidden="true" className="text-sm">{emoji}</span>{n}
        </button>
      ))}
      {!readOnly && (
        <div ref={panel} className="relative">
          <button type="button" aria-label="Add a reaction" aria-expanded={open} onClick={() => setOpen((o) => !o)}
                  className="inline-flex size-7 items-center justify-center rounded-full text-muted-foreground outline-none hover:bg-muted focus-visible:ring-3 focus-visible:ring-ring/50">
            <SmilePlusIcon aria-hidden="true" className="size-4" />
          </button>
          {open && (
            <div role="dialog" aria-label="Pick a reaction" className="absolute bottom-full left-0 z-50 mb-1 rounded-xl border bg-popover p-1 shadow-lg">
              {full ? (
                <Suspense fallback={<p className="p-4 text-sm text-muted-foreground">Loading emoji…</p>}>
                  <EmojiPicker onEmojiClick={(data) => pick(data.emoji)} lazyLoadEmojis skinTonesDisabled={false}
                               previewConfig={{ showPreview: false }} width={300} height={360}
                               // native emoji: nothing is fetched from another site (the CSP wouldn't allow it)
                               emojiStyle={"native" as never} theme={"auto" as never} />
                </Suspense>
              ) : (
                <div className="flex items-center gap-0.5">
                  {quick.map((emoji) => (
                    <button key={emoji} type="button" aria-label={`React with ${emoji}`} onClick={() => pick(emoji)}
                            className="rounded-md px-1.5 py-1 text-lg hover:bg-muted">{emoji}</button>
                  ))}
                  <button type="button" onClick={() => setFull(true)}
                          className="rounded-md px-2 py-1 text-xs text-muted-foreground hover:bg-muted">More…</button>
                </div>
              )}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
