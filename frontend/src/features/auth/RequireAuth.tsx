import { type ReactNode, useState } from "react";
import { Navigate, useLocation } from "react-router";
import { FullPageSpinner } from "@/shared/ui/FullPageSpinner";
import { AdminSetupGate } from "./AdminSetupGate";
import { WelcomeDialog } from "./WelcomeDialog";
import { ChooseNewPasswordGate } from "./ChooseNewPasswordGate";
import { useMe } from "./useMe";

/**
 * Logged-out visitors go to /login?returnTo=<this page> and come back here after logging in. An administrator
 * without a second factor sees only its setup (E23-S03).
 */
export function RequireAuth({ children }: { children: ReactNode }) {
  const { data: me, isPending } = useMe();
  const location = useLocation();
  // Sticky: a refetch of "me" (window focus, live reconnect) right after the setup must not take the recovery codes
  // off screen before they're saved. The gate closes when its panel says they are.
  const [setupOpen, setSetupOpen] = useState(false);
  // Once they've saved the codes, "me" still says the setup is needed until its refetch lands: that stale answer
  // mustn't open the gate again (it stayed open until a reload, e.g. on an app's consent page).
  const [setupDone, setSetupDone] = useState(false);
  if (me?.twoFactorSetupRequired && !setupOpen && !setupDone) setSetupOpen(true);
  if (isPending) return <FullPageSpinner />;
  if (!me) {
    const returnTo = encodeURIComponent(location.pathname + location.search);
    return <Navigate to={`/login?returnTo=${returnTo}`} replace />;
  }
  if (me.passwordChangeRequired) return <ChooseNewPasswordGate me={me} />;          // E37-S06
  if (setupOpen) return <AdminSetupGate onDone={() => { setSetupDone(true); setSetupOpen(false); }} />;
  return <>{children}{me.welcomePending && <WelcomeDialog me={me} />}</>;
}