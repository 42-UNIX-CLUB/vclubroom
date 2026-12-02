import { UsersRoundIcon } from "lucide-react";
import { Link } from "react-router";
import { toast } from "sonner";
import { Button } from "@/shared/ui/button";
import { EmptyState } from "@/shared/ui/EmptyState";
import { PageHeader } from "@/shared/ui/PageHeader";
import { Skeleton } from "@/shared/ui/skeleton";
import { useCommunityClub, useCreateCommunityClub } from "./api";

/**
 * Admin › Community (E30-S03): create the platform's community club, once. It's open, active at once, with the admin
 * as owner and public spaces anyone signed in can read and post in.
 */
export function CommunityPage() {
  const { data: club, isPending } = useCommunityClub();
  const create = useCreateCommunityClub();
  return (
    <>
      <PageHeader title="Community" level={2}
                  description="The platform's own club: a public place where everyone can meet, whatever their clubs." />
      {isPending ? <Skeleton className="h-32 max-w-xl" /> : club ? (
        <div className="max-w-xl space-y-3 rounded-xl border p-4 text-sm">
          <p>
            <Link to={`/c/${club.slug}`} className="font-medium underline">{club.name}</Link> is live. It comes first in the
            directory, and its new posts appear in everyone's feed.
          </p>
          <p className="text-muted-foreground">
            Add other admins as co-owners in its Settings › Ownership, and appoint moderators with a club role that has
            Moderate content (Settings › Roles).
          </p>
        </div>
      ) : (
        <EmptyState icon={UsersRoundIcon} title="No community club yet"
                    description="Create it once: you become its owner. It gets General, Introductions and Help spaces that anyone signed in can read and post in."
                    action={(
                      <Button disabled={create.isPending}
                              onClick={() => create.mutate(undefined, {
                                onSuccess: () => toast.success("Community club created"),
                                onError: (e) => toast.error(e.message),
                              })}>
                        Create the community club
                      </Button>
                    )} />
      )}
    </>
  );
}
