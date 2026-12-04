import { useCallback, useEffect, useRef, useState } from "react";

/** How often a client says "I'm typing" while I type (the server drops more than one per 2 s anyway). */
export const TYPING_SEND_EVERY_MS = 3000;
/** A typing line fades this long after the last signal (E40-S01). */
export const TYPING_FADES_AFTER_MS = 6000;

export type Typist = { id?: string; displayName?: string; login?: string };

/** Calls send at most every 3 s while I type; stop() after sending, so the next keystroke signals again. */
export function useTypingSignal(send: () => void) {
  const last = useRef(0);
  const typed = useCallback(() => {
    const now = Date.now();
    if (now - last.current < TYPING_SEND_EVERY_MS) return;
    last.current = now;
    send();
  }, [send]);
  const stop = useCallback(() => { last.current = 0; }, []);
  return { typed, stop };
}

/** Who's typing in this room: added by each signal, gone 6 s later or when their message arrives. */
export function useTypists(myId: string | undefined) {
  const [typists, setTypists] = useState<Record<string, { name: string; until: number }>>({});

  useEffect(() => {
    const ids = Object.keys(typists);
    if (ids.length === 0) return;
    const next = Math.min(...ids.map((id) => typists[id]!.until)) - Date.now();
    const timer = setTimeout(() => {
      const now = Date.now();
      setTypists((all) => Object.fromEntries(Object.entries(all).filter(([, t]) => t.until > now)));
    }, Math.max(next, 0) + 50);
    return () => clearTimeout(timer);
  }, [typists]);

  const typing = useCallback((who: Typist | undefined) => {
    if (!who?.id || who.id === myId) return;
    const name = who.displayName || who.login || "Someone";
    setTypists((all) => ({ ...all, [who.id!]: { name, until: Date.now() + TYPING_FADES_AFTER_MS } }));
  }, [myId]);

  const stopped = useCallback((id: string | undefined) => {
    if (!id) return;
    setTypists((all) => {
      if (!(id in all)) return all;
      return Object.fromEntries(Object.entries(all).filter(([key]) => key !== id));
    });
  }, []);

  return { names: Object.values(typists).map((t) => t.name), typing, stopped };
}

/** "Ana is typing", "Ana and Rui are typing", "Several people are typing". */
export function typingText(names: string[]): string | null {
  if (names.length === 0) return null;
  if (names.length === 1) return `${names[0]} is typing`;
  if (names.length === 2) return `${names[0]} and ${names[1]} are typing`;
  return "Several people are typing";
}

/** One muted line above the composer, with three pixel dots that step (still under reduced motion). */
export function TypingLine({ names }: { names: string[] }) {
  const text = typingText(names);
  return (
    <p className="flex h-5 min-w-0 items-center gap-1 px-1 text-xs text-muted-foreground" data-testid="typing-line">
      {text && (
        <>
          <span aria-hidden="true" className="inline-flex items-end gap-0.5">
            {[0, 1, 2].map((i) => (
              <span key={i} className="typing-dot size-1 bg-current motion-reduce:animate-none"
                    style={{ animationDelay: `${i * 200}ms` }} />
            ))}
          </span>
          {/* The names truncate so "is typing" stays visible on a narrow phone (design review). */}
          <span className="max-w-[60%] truncate">{text.replace(/ (is|are) typing$/, "")}</span>
          <span className="shrink-0">{text.endsWith("are typing") ? "are typing" : "is typing"}</span>
        </>
      )}
    </p>
  );
}
