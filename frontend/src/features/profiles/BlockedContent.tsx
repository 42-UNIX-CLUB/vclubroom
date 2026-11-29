import { type ReactNode, useState } from "react";
import { Button } from "@/shared/ui/button";
import { useBlockedIds } from "./api";

/**
 * E25-S01: what someone I blocked wrote, collapsed to one line for me ("Show" opens it). Nothing changes for anyone
 * else, and the author isn't told.
 */
export function BlockedContent({ authorId, kind, children }: { authorId?: string; kind: "post" | "comment" | "message"; children: ReactNode }) {
  const blocked = useBlockedIds();
  const [shown, setShown] = useState(false);
  if (!authorId || !blocked.has(authorId) || shown) return <>{children}</>;
  return (
    <p className="flex items-center gap-2 text-sm text-muted-foreground italic">
      A {kind} from someone you blocked.
      <Button variant="link" size="sm" className="h-auto p-0" onClick={() => setShown(true)}>Show</Button>
    </p>
  );
}
