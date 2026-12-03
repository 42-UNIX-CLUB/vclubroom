import { Link } from "react-router";
import { Switch } from "@/shared/ui/switch";
import type { components } from "@/shared/api/schema";
import earlyBird from "./badges/badge-early-bird.svg";
import finisher from "./badges/badge-finisher.svg";
import firstFinish from "./badges/badge-first-finish.svg";
import streak100 from "./badges/badge-streak-100.svg";
import streak30 from "./badges/badge-streak-30.svg";
import streak7 from "./badges/badge-streak-7.svg";
import { useBadges, useShowBadges } from "./api";

type Badge = components["schemas"]["GoalBadge"];

/** Badge art (UX, 16 px pixel pins shown at 32 px) and words that say what you did, never a rank (E36-S03). */
const BADGES: Record<string, { art: string; name: string; says: (club: string) => string }> = {
  FIRST_FINISH: { art: firstFinish, name: "First finish", says: (c) => `Finished a first goal in ${c}` },
  FINISHER: { art: finisher, name: "Finisher", says: (c) => `Finished 5 goals in ${c}` },
  EARLY_BIRD: { art: earlyBird, name: "Early bird", says: () => "Finished 3 days early" },
  STREAK_7: { art: streak7, name: "7 in a row", says: (c) => `Kept a challenge going 7 times in a row in ${c}` },
  STREAK_30: { art: streak30, name: "30 in a row", says: (c) => `Kept a challenge going 30 times in a row in ${c}` },
  STREAK_100: { art: streak100, name: "100 in a row", says: (c) => `Kept a challenge going 100 times in a row in ${c}` },
};

function Pin({ badge }: { badge: Badge }) {
  const info = BADGES[badge.kind ?? ""];
  if (!info) return null;
  return (
    <li className="flex items-center gap-2 text-sm" title={info.says(badge.clubName ?? "the club")}>
      <img src={info.art} alt="" width={32} height={32} className="shrink-0 [image-rendering:pixelated]" />
      <span>
        <span className="font-medium">{info.name}</span>
        <span className="text-muted-foreground"> · <Link to={`/c/${badge.clubSlug}`} className="hover:underline">{badge.clubName}</Link></span>
        <span className="block text-xs text-muted-foreground">{info.says(badge.clubName ?? "the club")}</span>
      </span>
    </li>
  );
}

/** Someone's badges on their profile, per club (E36-S03). Nothing when they have none or hide them. */
export function BadgeList({ userId }: { userId?: string }) {
  const { data } = useBadges(userId);
  if (!data?.badges?.length) return null;
  return (
    <section aria-labelledby="profile-badges" className="space-y-3">
      <h2 id="profile-badges" className="text-lg font-semibold">Badges</h2>
      {data.shown === false && <p className="text-xs text-muted-foreground">Only you see these: they're hidden from your profile.</p>}
      <ul className="grid gap-3 sm:grid-cols-2">{data.badges.map((b) => <Pin key={`${b.clubId}-${b.kind}`} badge={b} />)}</ul>
    </section>
  );
}

/** Settings: "Show my badges on my profile" (on by default). */
export function BadgeSettings({ userId }: { userId: string }) {
  const { data } = useBadges(userId);
  const show = useShowBadges(userId);
  return (
    <label className="flex items-center justify-between gap-4 text-sm">
      <span>
        <span className="font-medium">Show my badges on my profile</span>
        <span className="block text-xs text-muted-foreground">Badges come from club goals. Hidden, only you see them.</span>
      </span>
      <Switch checked={data?.shown ?? true} disabled={show.isPending} onCheckedChange={(on) => show.mutate(on)} />
    </label>
  );
}
