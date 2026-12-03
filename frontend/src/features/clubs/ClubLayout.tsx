import { ChevronDownIcon, SearchXIcon } from "lucide-react";
import { useEffect, useState } from "react";
import { Link, Navigate, NavLink, Outlet, useLocation, useParams } from "react-router";
import { useMe } from "@/features/auth";
import { JoinButton, type MembershipView, useMyMembership } from "@/features/membership";
import { SpaceSidebar } from "@/features/spaces";
import { ApiError } from "@/shared/api/errors";
import { usePageTitle } from "@/shared/lib/usePageTitle";
import { cn } from "@/shared/lib/utils";
import { buttonVariants } from "@/shared/ui/button";
import { ClubAvatar } from "@/shared/ui/ClubAvatar";
import { EmptyState } from "@/shared/ui/EmptyState";
import { FullPageSpinner } from "@/shared/ui/FullPageSpinner";
import { type ClubStatus, StatusBadge } from "@/shared/ui/StatusBadge";
import { type Club, useClub } from "./api";
import { ArchivedBanner } from "./ArchivedBanner";
import { ClubAboutPanel } from "./ClubAboutPanel";
import { visibleSettingsTabs } from "./settingsTabs";

type Viewer = { membership: MembershipView | undefined; admin: boolean; active: boolean };

const SECTIONS: { path: string; label: string; visible?: (viewer: Viewer) => boolean }[] = [
  { path: "", label: "Home" },
  { path: "events", label: "Events" },
  { path: "goals", label: "Goals", visible: ({ membership, admin }) => !!membership?.member || admin },     // E36
  { path: "members", label: "Members", visible: ({ membership, admin }) => !!membership?.member || admin },
  { path: "history", label: "History" },
  // An archived club is read-only: nothing left to manage until a revival (E14-S02).
  { path: "settings", label: "Settings", visible: ({ membership, active }) => active && visibleSettingsTabs(membership).length > 0 },
];

const sectionClass = ({ isActive }: { isActive: boolean }) => cn(
  "shrink-0 rounded-md px-3 py-1.5 text-sm font-medium transition-colors hover:bg-muted",
  isActive ? "bg-muted text-foreground" : "text-muted-foreground",
);

/**
 * Frame of every /c/:slug page (08-frontend §9.2): header, then sidebar · page · about panel
 * (stacked on phones). Loads the club once; pages read it with useCurrentClub().
 */
export function ClubLayout() {
  const { slug = "" } = useParams();
  const { data: club, error, isPending } = useClub(slug);
  const { data: me } = useMe();
  const { data: membership } = useMyMembership(club?.id ?? "", !!club?.id);
  // Phones: the channels fold away behind a button (they would push the page down), and fold back after a choice.
  const [channelsOpen, setChannelsOpen] = useState(false);
  const { pathname, search } = useLocation();
  useEffect(() => setChannelsOpen(false), [pathname]);
  const section = SECTIONS.find(({ path }) => path && pathname.startsWith(`/c/${slug}/${path}`))?.label;
  usePageTitle(section, club?.name);

  if (isPending) return <FullPageSpinner />;
  if (error) {
    if (error instanceof ApiError && error.status === 404) {
      return (
        <EmptyState
          icon={SearchXIcon}
          title="Club not found"
          description="This club does not exist, or it is still waiting for approval."
          action={<Link to="/clubs" className={buttonVariants({ variant: "outline" })}>Browse clubs</Link>}
        />
      );
    }
    throw error;                                   // the route's error page takes over
  }

  // An old address (E04-S05): go to the current one, keeping the rest of the path.
  if (club.slug && club.slug !== slug) {
    return <Navigate to={pathname.replace(`/c/${slug}`, `/c/${club.slug}`) + search} replace />;
  }

  const open = club.status === "ACTIVE" || club.status === "ARCHIVED";
  return (
    <div className="space-y-6">
      <ClubHeader club={club} />
      {!open && <ReviewNotice club={club} />}
      {club.status === "ARCHIVED" && <ArchivedBanner club={club} />}
      <div className={cn("grid gap-6", open && "md:grid-cols-[12rem_minmax(0,1fr)] lg:grid-cols-[12rem_minmax(0,1fr)_16rem]")}>
        {open && (
          <aside aria-label="Club sections" className="min-w-0">
            <nav className="flex gap-1 overflow-x-auto pr-8 [mask-image:linear-gradient(to_right,black_calc(100%-2rem),transparent)] md:flex-col md:pr-0 md:[mask-image:none]">
              {SECTIONS.filter(({ visible }) => !visible || visible({ membership, admin: !!me?.admin, active: club.status === "ACTIVE" })).map(({ path, label }) => (
                <NavLink key={label} to={path ? `/c/${slug}/${path}` : `/c/${slug}`} end={!path} className={sectionClass}>
                  {label}
                </NavLink>
              ))}
            </nav>
            <button
              type="button"
              aria-expanded={channelsOpen}
              aria-controls="club-channels"
              onClick={() => setChannelsOpen((open) => !open)}
              className="mt-3 flex w-full items-center justify-between rounded-md border px-3 py-2 text-sm font-medium outline-none focus-visible:ring-3 focus-visible:ring-ring/50 md:hidden"
            >
              Channels
              <ChevronDownIcon className={cn("size-4 transition-transform", channelsOpen && "rotate-180")} aria-hidden="true" />
            </button>
            <div id="club-channels" className={cn(!channelsOpen && "hidden md:block")}>
              <SpaceSidebar clubId={club.id ?? ""} clubSlug={slug} />
            </div>
          </aside>
        )}
        <section className="min-w-0">
          <Outlet context={club} />
        </section>
        {open && <ClubAboutPanel club={club} />}
      </div>
    </div>
  );
}

function ClubHeader({ club }: { club: Club }) {
  return (
    <header className="overflow-hidden rounded-xl border bg-card">
      {club.bannerUrl
        ? <img src={club.bannerUrl} alt="" className="h-32 w-full object-cover sm:h-44" />
        : <div className="h-32 bg-linear-to-r from-primary/25 via-primary/10 to-muted sm:h-44" aria-hidden="true" />}
      <div className="flex flex-wrap items-end gap-4 px-4 pb-4 sm:px-6">
        <div className="-mt-5 self-start rounded-full bg-card p-1">
          <ClubAvatar name={club.name ?? ""} url={club.avatarUrl} size="lg" />
        </div>
        <div className="min-w-0 flex-1 space-y-1 pt-3">
          <div className="flex flex-wrap items-center gap-2">
            <h1 className="text-2xl font-semibold tracking-tight break-words">{club.name}</h1>
            <StatusBadge status={club.status as ClubStatus} />
          </div>
          {club.tagline && <p className="text-muted-foreground">{club.tagline}</p>}
        </div>
        {/* Its own row on phones, so the club's name keeps the width it needs. */}
        <div className="w-full sm:w-auto">
          <JoinButton club={{ id: club.id ?? "", name: club.name ?? "", status: club.status ?? "", joinPolicy: club.joinPolicy ?? "" }} />
        </div>
      </div>
    </header>
  );
}

/** A club that is not open yet: only its founder and the admins can see this page. */
function ReviewNotice({ club }: { club: Club }) {
  const rejected = club.status === "REJECTED";
  return (
    <div role="status" className={cn("rounded-xl border p-4 text-sm", rejected ? "border-destructive/40 bg-destructive/5" : "bg-muted/50")}>
      <p className="font-medium">{rejected ? "This request was rejected" : "Waiting for approval"}</p>
      <p className="text-muted-foreground">
        {rejected
          ? club.reviewNote ?? "No reason was given."
          : "An admin will review this request. Until then only you and the admins can see this page."}
      </p>
    </div>
  );
}
