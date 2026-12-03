import { Link } from "react-router";
import { nextItem, useClubGoals } from "./api";
import { Faces } from "./Faces";
import { SegmentedBar } from "./SegmentedBar";
import { useTickWithUndo } from "./useTickWithUndo";

/**
 * The club's featured goal, as a slim strip on the club page (E36-S01): one focal point, finishers' faces only, and a
 * one-tap "I'm done" for my next unfinished item. Nothing for non-members, or when nothing is featured.
 */
export function FeaturedGoalStrip({ clubId, slug }: { clubId: string; slug: string }) {
  const { data: goals } = useClubGoals(clubId);
  const tick = useTickWithUndo();
  const goal = goals?.find((g) => g.featured);
  if (!goal) return null;
  const next = nextItem(goal);
  const total = goal.itemCount ?? 0;
  const done = goal.myDone ?? 0;
  const lastDone = [...(goal.items ?? [])].reverse().find((i) => (i.doneCount ?? 0) > 0);
  return (
    <section aria-label="Featured goal" className="flex flex-wrap items-center gap-3 rounded-xl border bg-muted/30 px-4 py-3 text-sm">
      <Link to={`/c/${slug}/goals/${goal.id}`} className="font-medium hover:underline">{goal.title}</Link>
      <SegmentedBar done={done} total={total} />
      <span className="text-muted-foreground">{done} of {total}{goal.progress === "PERSONAL" ? " by you" : ""}</span>
      {goal.progress === "PERSONAL" && lastDone && (
        <span className="flex items-center gap-1.5 text-xs text-muted-foreground">
          <Faces people={lastDone.finishers} /> {lastDone.doneCount} of {goal.joiners} at “{lastDone.title}”
        </span>
      )}
      {next && !goal.ended && (goal.progress === "PERSONAL" || goal.joined || goal.canManage) && (
        <button type="button" onClick={() => tick(next.id ?? "", true, next.title)}
                className="ml-auto min-h-11 rounded-lg bg-amber-400 px-3 font-medium text-black hover:bg-amber-300">
          I'm done: {next.title}
        </button>
      )}
    </section>
  );
}
