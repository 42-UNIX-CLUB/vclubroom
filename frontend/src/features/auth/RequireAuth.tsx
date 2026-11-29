import { type ReactNode, useState } from "react";
import { Navigate, useLocation } from "react-router";
import { FullPageSpinner } from "@/shared/ui/FullPageSpinner";
import { AdminSetupGate } from "./AdminSetupGate";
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
  if (me?.twoFactorSetupRequired && !setupOpen) setSetupOpen(true);
  if (isPending) return <FullPageSpinner />;
  if (!me) {
    const returnTo = encodeURIComponent(location.pathname + location.search);
    return <Navigate to={`/login?returnTo=${returnTo}`} replace />;
  }
  if (setupOpen) return <AdminSetupGate onDone={() => setSetupOpen(false)} />;
  return <>{children}</>;
}