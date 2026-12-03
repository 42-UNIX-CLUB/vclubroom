import { toast } from "sonner";
import { Button } from "@/shared/ui/button";
import { useFollow, useFollowStats } from "./api";

/** Follow or unfollow someone (E32-S07); friends are separate. */
export function FollowButton({ userId, name }: { userId: string; name: string }) {
  const { data } = useFollowStats(userId);
  const follow = useFollow(userId);
  const following = !!data?.followedByMe;
  return (
    <Button size="sm" variant={following ? "outline" : "default"} disabled={!data || follow.isPending}
            aria-label={following ? `Unfollow ${name}` : `Follow ${name}`}
            onClick={() => follow.mutate(!following, { onError: (e) => toast.error(e.message) })}>
      {following ? "Following" : "Follow"}
    </Button>
  );
}

/** "12 followers · 3 following" on a profile. */
export function FollowCounts({ userId }: { userId: string }) {
  const { data } = useFollowStats(userId);
  if (!data) return null;
  const followers = data.followers ?? 0;
  return (
    <span className="text-sm text-muted-foreground">
      <strong className="text-foreground tabular-nums">{followers}</strong> {followers === 1 ? "follower" : "followers"} ·{" "}
      <strong className="text-foreground tabular-nums">{data.following ?? 0}</strong> following
    </span>
  );
}
