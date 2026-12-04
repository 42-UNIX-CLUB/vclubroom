import { FlagIcon } from "lucide-react";
import { Link } from "react-router";
import { toast } from "sonner";
import { formatRelative } from "@/shared/lib/dates";
import { Badge } from "@/shared/ui/badge";
import { Button } from "@/shared/ui/button";
import { EmptyState } from "@/shared/ui/EmptyState";
import { Skeleton } from "@/shared/ui/skeleton";
import { type Report, useDecideReport } from "./api";

const REASON: Record<string, string> = { SPAM: "Spam", HARASSMENT: "Harassment", INAPPROPRIATE: "Inappropriate", OTHER: "Other" };
const WHAT: Record<string, string> = { POST: "Post", COMMENT: "Comment", MESSAGE: "Chat message", USER: "Person", DIRECT_MESSAGE: "Direct message",
  COMMUNITY_POST: "Community post", ROOM_MESSAGE: "Community chat message", EMOJI: "Custom emoji" };

/** Open reports, newest first: what, by whom it was written, why, and Dismiss / Handled (E25-S02). */
export function ReportQueue({ reports, isPending }: { reports: Report[] | undefined; isPending: boolean }) {
  const decide = useDecideReport();
  if (isPending) return <Skeleton className="h-32" />;
  if (!reports?.length) return <EmptyState icon={FlagIcon} title="No open reports" description="When someone reports something, it shows up here." />;
  const act = (reportId: string, handled: boolean) => decide.mutate({ reportId, handled }, {
    onSuccess: () => toast.success(handled ? "Marked handled. The reporter is told it was dealt with." : "Dismissed. The reporter is told it was dealt with."),
    onError: (error) => toast.error(error.message),
  });
  return (
    <ul aria-label="Reports" className="space-y-3">
      {reports.map((r) => (
        <li key={r.id} className="space-y-2 rounded-xl border p-4 text-sm">
          <p className="flex flex-wrap items-center gap-2">
            <Badge variant="secondary">{WHAT[r.targetType ?? ""] ?? r.targetType}</Badge>
            <Badge variant="outline">{REASON[r.reason ?? ""] ?? r.reason}</Badge>
            <span className="text-muted-foreground">
              by {r.targetAuthor?.displayName ?? "someone"}{r.createdAt ? ` · reported ${formatRelative(r.createdAt)}` : ""}
            </span>
          </p>
          {r.deleted ? <p className="italic text-muted-foreground">Already deleted.</p>
            : r.excerpt && <blockquote className="border-l-2 pl-3 break-words">{r.excerpt}</blockquote>}
          {r.details && <p className="text-muted-foreground">“{r.details}”</p>}
          <div className="flex flex-wrap gap-2">
            {r.link && <Link to={r.link} className="self-center underline underline-offset-4">Open</Link>}
            <Button size="sm" variant="outline" disabled={decide.isPending} onClick={() => act(r.id ?? "", false)}>Dismiss</Button>
            <Button size="sm" disabled={decide.isPending} onClick={() => act(r.id ?? "", true)}>Handled</Button>
          </div>
        </li>
      ))}
    </ul>
  );
}
