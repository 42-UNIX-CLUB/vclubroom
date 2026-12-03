import { MessageCircleIcon, ShieldXIcon, Trash2Icon } from "lucide-react";
import { Link } from "react-router";
import { toast } from "sonner";
import { MediaView } from "@/features/media";
import { ReportButton } from "@/features/reports";
import { formatDateTime, formatRelative } from "@/shared/lib/dates";
import { Button } from "@/shared/ui/button";
import { PersonLink } from "@/shared/ui/PersonLink";
import { ReactionBar } from "@/shared/ui/ReactionBar";
import { type CommunityPost, useCommunityModeration, useDeletePost, useReactToPost, useRemovePost } from "./api";

/** One community post or reply: who, when, its topic, text, images, and its replies' count linking to the thread. */
export function CommunityPostCard({ post, linkToThread = true, showTopic = true }: {
  post: CommunityPost;
  linkToThread?: boolean;
  showTopic?: boolean;
}) {
  const remove = useDeletePost();
  const moderate = useRemovePost();
  const react = useReactToPost();
  const { data: moderation } = useCommunityModeration();
  if (post.deleted) {
    return <li className="p-4 text-sm text-muted-foreground italic">{post.hidden ? "Removed by a moderator." : "This was deleted."}</li>;
  }
  const name = post.author?.displayName ?? post.author?.login ?? "Someone";
  return (
    <li className="space-y-2 p-4">
      <div className="flex flex-wrap items-baseline gap-x-2 text-sm">
        <PersonLink login={post.author?.login} name={name} className="font-medium" />
        {post.author?.login && <span className="text-muted-foreground">@{post.author.login}</span>}
        <time dateTime={post.createdAt} title={post.createdAt ? formatDateTime(post.createdAt) : ""} className="text-xs text-muted-foreground">
          {post.createdAt ? formatRelative(post.createdAt) : ""}
        </time>
        {showTopic && post.topic && !post.rootId && (
          <span className="rounded-full bg-muted px-2 text-xs text-muted-foreground">{post.topic.name}</span>
        )}
      </div>
      {post.body && <p className="text-sm break-words whitespace-pre-wrap">{post.body}</p>}
      {!!post.media?.length && (
        <div className="grid max-w-md grid-cols-2 gap-2">
          {post.media.map((m) => <MediaView key={m.id} media={m} />)}
        </div>
      )}
      <div className="flex flex-wrap items-center gap-1">
        <ReactionBar counts={post.reactionCounts} mine={post.myReactions}
                     onToggle={(emoji, add) => react.mutate({ postId: post.id ?? "", emoji, add }, { onError: (e) => toast.error(e.message) })} />
        {linkToThread && !post.rootId && (
          <Link to={`/community/posts/${post.id}`} aria-label={`Replies: ${post.replyCount ?? 0}`}
                className="inline-flex items-center gap-1 rounded-md px-2 py-1 text-xs text-muted-foreground hover:bg-muted">
            <MessageCircleIcon aria-hidden="true" className="size-3.5" /> {post.replyCount ?? 0}
          </Link>
        )}
        {post.mine ? (
          <Button variant="ghost" size="sm" aria-label="Delete" disabled={remove.isPending}
                  onClick={() => remove.mutate(post.id ?? "", { onError: (e) => toast.error(e.message) })}>
            <Trash2Icon aria-hidden="true" className="size-3.5" />
          </Button>
        ) : (
          <ReportButton targetType="COMMUNITY_POST" targetId={post.id ?? ""} variant="icon" />
        )}
        {moderation?.moderator && !post.mine && (
          <Button variant="ghost" size="sm" aria-label="Remove as moderator" disabled={moderate.isPending}
                  onClick={() => moderate.mutate(post.id ?? "", {
                    onSuccess: () => toast.success("Removed. The author is told."),
                    onError: (e) => toast.error(e.message),
                  })}>
            <ShieldXIcon aria-hidden="true" className="size-3.5" />
          </Button>
        )}
      </div>
    </li>
  );
}
