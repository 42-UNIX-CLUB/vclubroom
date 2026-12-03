/** The API's areas, as the backend has them (shared.security.ApiArea): one read and one write scope each. */
export const AREAS = [
  { id: "profile", label: "Profile", description: "Your profile, and the people directory" },
  { id: "clubs", label: "Clubs", description: "Clubs: their spaces, channels, members, roles and invitations" },
  { id: "forum", label: "Forum", description: "Posts, comments and reactions" },
  { id: "chat", label: "Chat", description: "Chat messages" },
  { id: "events", label: "Events", description: "Events, RSVPs and calendars" },
  { id: "notifications", label: "Notifications", description: "Notifications and their preferences" },
  { id: "support", label: "Support", description: "Support tickets" },
  { id: "media", label: "Uploads", description: "Uploads" },
] as const;

/**
 * Sign-in scopes, with no access to the API: any app's "openid" (E31-S01), and first-party platforms' own (E28-S03),
 * which tell them more.
 */
const FIRST_PARTY: Record<string, { area: string; description: string; access: string }> = {
  openid: {
    area: "Sign-in",
    access: "know who you are",
    description: "Your account id, username and name, and how you signed in. Nothing in your clubs or messages.",
  },
  "clubs:roles": {
    area: "Your clubs",
    access: "know your roles",
    description: "Which clubs you're in, whether you own them, and your roles and permissions in each. Nothing posted in them.",
  },
  "platform:identity": {
    area: "Platform sign-in",
    access: "know who you are, in detail",
    description: "Your account id, login and status, whether it's linked to 42, and how you signed in. Only for club platforms an admin trusts.",
  },
  "uc-os:connect": {
    area: "Sign-in",
    access: "know who you are",
    description: "Your account id, login and status, whether it's linked to 42, and how you signed in. Nothing in your clubs or messages.",
  },
};

/** Active (not expired) tokens per person (backend AccessTokenService.MAX_ACTIVE). */
export const MAX_ACTIVE_TOKENS = 5;

export const EXPIRY_CHOICES = [
  { id: "7", label: "7 days" },
  { id: "30", label: "30 days" },
  { id: "60", label: "60 days" },
  { id: "90", label: "90 days" },
  { id: "365", label: "1 year" },
  { id: "date", label: "A date" },
  { id: "never", label: "Never" },
] as const;

export type ExpiryChoice = (typeof EXPIRY_CHOICES)[number]["id"];

/** When a token made now expires: a number of days, the end of a chosen day (local time), or never (null). */
export function expiresAt(choice: ExpiryChoice, date: string, now = new Date()): string | null {
  if (choice === "never") return null;
  if (choice === "date") return new Date(`${date}T23:59:59`).toISOString();
  return new Date(now.getTime() + Number(choice) * 24 * 60 * 60 * 1000).toISOString();
}

/** "Forum: read, write · Profile: read", in the areas' order, then first-party sign-in ("Sign-in: know who you are"). */
export function describeScopes(scopes: readonly string[]): string {
  return [
    ...AREAS.flatMap((area) => {
      const kinds = ["read", "write"].filter((kind) => scopes.includes(`${area.id}:${kind}`));
      return kinds.length ? [`${area.label}: ${kinds.join(", ")}`] : [];
    }),
    ...Object.entries(FIRST_PARTY).filter(([id]) => !(id === "openid" && (scopes.includes("uc-os:connect") || scopes.includes("platform:identity")))).filter(([id]) => scopes.includes(id)).map(([, about]) => `${about.area}: ${about.access}`),
  ].join(" · ");
}

/** "forum:write" → its area and what it allows, for the consent page and authorized apps (E20-S05). */
export function describeScope(scope: string): { area: string; description: string; access: string } | null {
  if (FIRST_PARTY[scope]) return FIRST_PARTY[scope];
  const [id, kind] = scope.split(":");
  const area = AREAS.find((a) => a.id === id);
  if (!area || (kind !== "read" && kind !== "write")) return null;
  return { area: area.label, description: area.description, access: kind === "read" ? "read" : "create, change and delete" };
}
