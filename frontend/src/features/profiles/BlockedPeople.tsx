import { Link } from "react-router";
import { toast } from "sonner";
import { Button } from "@/shared/ui/button";
import { useBlock, useBlocks } from "./api";

/** Settings › Blocked people (E25-S01). */
export function BlockedPeople() {
  const { data: blocked = [] } = useBlocks();
  const change = useBlock();
  if (blocked.length === 0) return <p className="text-sm text-muted-foreground">You haven't blocked anyone. You can block someone from their profile.</p>;
  return (
    <ul aria-label="Blocked people" className="max-w-lg divide-y rounded-xl border">
      {blocked.map(({ person }) => (
        <li key={person?.id} className="flex items-center justify-between gap-3 p-3 text-sm">
          <Link to={`/u/${person?.login}`} className="font-medium hover:underline">{person?.displayName}</Link>
          <Button variant="outline" size="sm" disabled={change.isPending} onClick={() => change.mutate({ userId: person?.id ?? "", block: false }, {
            onSuccess: () => toast.success(`${person?.displayName ?? "They"} can reach you again.`),
            onError: (error) => toast.error(error.message),
          })}>Unblock</Button>
        </li>
      ))}
    </ul>
  );
}
