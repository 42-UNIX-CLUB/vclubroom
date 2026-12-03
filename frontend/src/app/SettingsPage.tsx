import { useEffect } from "react";
import { useLocation } from "react-router";
import { PasswordForm, TwoFactorPanel, useMe } from "@/features/auth";
import { CalendarFeedPanel } from "@/features/calendar";
import { MessagingSettingsForm } from "@/features/conversations";
import { ActivitySharingForm } from "@/features/feed";
import { FriendsPanel } from "@/features/friends";
import { AppsPanel, AuthorizedAppsPanel, TokensPanel } from "@/features/developer";
import { PreferencesForm } from "@/features/notifications";
import { BioForm, BlockedPeople, ProfileLookForm } from "@/features/profiles";
import { PageHeader } from "@/shared/ui/PageHeader";
import { ThemeToggle } from "@/shared/ui/ThemeToggle";

/** /settings: my own settings, one section per feature (08-frontend §3). */
export function SettingsPage() {
  const { data: me } = useMe();
  const { hash } = useLocation();
  useEffect(() => {                                        // /settings#tokens, from a token's expiry notification
    if (hash) document.getElementById(hash.slice(1))?.scrollIntoView?.();
  }, [hash]);
  return (
    <>
      <PageHeader title="Settings" />
      <div className="max-w-2xl space-y-10">
        {me?.login && (
          <section id="profile" aria-labelledby="profile-heading" className="space-y-3">
            <h2 id="profile-heading" className="text-lg font-semibold">Profile</h2>
            <BioForm login={me.login} />
            {me.id && <ProfileLookForm userId={me.id} />}
          </section>
        )}
        <section id="friends" aria-labelledby="friends-heading" className="space-y-3">
          <h2 id="friends-heading" className="text-lg font-semibold">Friends</h2>
          <FriendsPanel />
          <ActivitySharingForm />
        </section>
        <section id="messaging" aria-labelledby="messaging-heading" className="space-y-3">
          <h2 id="messaging-heading" className="text-lg font-semibold">Messaging</h2>
          <MessagingSettingsForm />
        </section>
        <section id="blocked" aria-labelledby="blocked-heading" className="space-y-3">
          <h2 id="blocked-heading" className="text-lg font-semibold">Blocked people</h2>
          <BlockedPeople />
        </section>
        <section id="theme" aria-labelledby="theme-heading" className="space-y-3">
          <h2 id="theme-heading" className="text-lg font-semibold">Theme</h2>
          <ThemeToggle />
        </section>
        <section id="notifications" aria-labelledby="notifications-heading" className="space-y-3">
          <h2 id="notifications-heading" className="text-lg font-semibold">Notifications</h2>
          <p className="text-sm text-muted-foreground">Choose how you hear about each thing. Changes are saved as you make them.</p>
          <PreferencesForm />
        </section>
        <section id="calendar" aria-labelledby="calendar-heading" className="space-y-3">
          <h2 id="calendar-heading" className="text-lg font-semibold">Calendar app</h2>
          <CalendarFeedPanel />
        </section>
        <section id="authorized-apps" aria-labelledby="authorized-apps-heading" className="space-y-3">
          <h2 id="authorized-apps-heading" className="text-lg font-semibold">Authorized apps</h2>
          <AuthorizedAppsPanel />
        </section>
        <section id="tokens" aria-labelledby="tokens-heading" className="space-y-3">
          <h2 id="tokens-heading" className="text-lg font-semibold">Developer tokens</h2>
          <TokensPanel />
        </section>
        <section id="apps" aria-labelledby="apps-heading" className="space-y-3">
          <h2 id="apps-heading" className="text-lg font-semibold">Your apps</h2>
          <AppsPanel />
        </section>
        <section id="security" aria-labelledby="security-heading" className="space-y-3">
          <h2 id="security-heading" className="text-lg font-semibold">Two-factor sign-in</h2>
          <TwoFactorPanel />
        </section>
        {me?.provider === "LOCAL" && (
          <section id="password" aria-labelledby="password-heading" className="space-y-3">
            <h2 id="password-heading" className="text-lg font-semibold">Password</h2>
            <PasswordForm />
          </section>
        )}
      </div>
    </>
  );
}
