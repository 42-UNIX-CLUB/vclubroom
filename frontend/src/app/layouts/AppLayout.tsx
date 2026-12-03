import { NewspaperIcon } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import { Link, NavLink, Outlet, useLocation } from "react-router";
import { PostLoginRedirect, UserMenu, useMe } from "@/features/auth";
import { OwnershipInvitations } from "@/features/membership";
import { MessagesNavLink } from "@/features/conversations";
import { NotificationBell } from "@/features/notifications";
import { PresenceHeartbeat } from "@/features/presence";
import { SiteFooter } from "@/features/platform";
import { cn } from "@/shared/lib/utils";
import { RealtimeProvider } from "@/shared/realtime/RealtimeProvider";
import { buttonVariants } from "@/shared/ui/button";
import { navLinkClass } from "./navLinkClass";

/** Top bar, page area and footer for every route; logged-in users also get the live connection. */
export function AppLayout() {
  const { data: me } = useMe();
  const location = useLocation();
  const loginLink = location.pathname === "/login"
    ? "/login"
    : `/login?returnTo=${encodeURIComponent(location.pathname + location.search)}`;
  const announcement = useRouteAnnouncement(location.pathname);

  return (
    <RealtimeProvider enabled={!!me}>
      <div className="flex min-h-svh flex-col bg-background">
        <PostLoginRedirect />
        {me && <PresenceHeartbeat />}
        <header className="sticky top-0 z-40 border-b bg-background/90 backdrop-blur">
          <div className="mx-auto flex h-14 max-w-6xl items-center gap-1 px-4 sm:gap-2">
            <Link to="/" className="mr-1 flex shrink-0 items-center gap-2 font-semibold sm:mr-4">
              <img src="/logo.svg" alt="" className="size-8 [image-rendering:pixelated]" />
              <span className="sr-only font-display text-2xl leading-none font-normal sm:not-sr-only">Virtual Clubroom</span>
            </Link>
            <nav className="flex items-center gap-0.5 sm:gap-1" aria-label="Main">
              <NavLink to="/clubs" className={topNavLinkClass}>Clubs</NavLink>
              {me && (
                <NavLink to="/feed" aria-label="Feed" className={(state) => cn(topNavLinkClass(state), "inline-flex items-center")}>
                  <NewspaperIcon aria-hidden="true" className="size-4 sm:hidden" />
                  <span className="hidden sm:inline">Feed</span>
                </NavLink>
              )}
              {me && <NavLink to="/calendar" className={topNavLinkClass}>Calendar</NavLink>}
              {me && <MessagesNavLink className={topNavLinkClass} />}
              {me?.admin && <NavLink to="/admin" className={topNavLinkClass}>Admin</NavLink>}
            </nav>
            <div className="ml-auto flex items-center gap-1">
              {me ? (
                <>
                  <NotificationBell />
                  <UserMenu me={me} />
                </>
              ) : (
                <Link to={loginLink} className={buttonVariants({ size: "sm" })}>Log in</Link>
              )}
            </div>
          </div>
        </header>
        {/* A single-page app doesn't load pages: screen readers hear the new page's title instead (WCAG 4.1.3). */}
        <p aria-live="polite" aria-atomic="true" className="sr-only">{announcement}</p>
        <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-8">
          {me && <OwnershipInvitations />}
          <Outlet />
        </main>
        <SiteFooter />
      </div>
    </RealtimeProvider>
  );
}

/** Top bar links: tighter on phones, so an admin's three links, the bell and the account menu fit in 320 px. */
function topNavLinkClass(state: { isActive: boolean }) {
  return cn(navLinkClass(state), "px-1.5 sm:px-3");
}

/** The page title after each navigation (not the first page): pages set it as they render (usePageTitle). */
function useRouteAnnouncement(pathname: string) {
  const [announcement, setAnnouncement] = useState("");
  const first = useRef(true);
  useEffect(() => {
    if (first.current) {
      first.current = false;
      return;
    }
    const id = setTimeout(() => setAnnouncement(document.title), 300);   // after a page's data names it
    return () => clearTimeout(id);
  }, [pathname]);
  return announcement;
}
