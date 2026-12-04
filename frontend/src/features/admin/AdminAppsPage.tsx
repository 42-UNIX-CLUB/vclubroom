import { AppWindowIcon } from "lucide-react";
import { toast } from "sonner";
import { Badge } from "@/shared/ui/badge";
import { Button } from "@/shared/ui/button";
import { EmptyState } from "@/shared/ui/EmptyState";
import { PageHeader } from "@/shared/ui/PageHeader";
import { Skeleton } from "@/shared/ui/skeleton";
import { useAdminApps, useTrustApp } from "./api";

/**
 * Admin › Apps (E31-S03): every app people registered for "Sign in with Virtual Clubroom". U-23: every app asks for
 * what it needs the same way, with people's consent; "Verified" (the trusted flag) only says admins checked the app.
 */
export function AdminAppsPage() {
  const { data: apps, isPending } = useAdminApps();
  const trust = useTrustApp();
  return (
    <>
      <PageHeader title="Apps" level={2}
                  description="Apps people registered to sign in with Virtual Clubroom. Mark an app as Verified once you've checked who runs it: people see the mark when it asks for access." />
      {isPending ? <Skeleton className="h-32" /> : !apps?.length ? (
        <EmptyState icon={AppWindowIcon} title="No apps yet" description="Apps registered in Settings › Your apps show up here." />
      ) : (
        <ul aria-label="Apps" className="divide-y rounded-xl border">
          {apps.map(({ app }) => (
            <li key={app?.id} className="flex flex-wrap items-center justify-between gap-3 p-3 text-sm">
              <div className="min-w-0 space-y-0.5">
                <p className="font-medium">{app?.name} {app?.trusted && <Badge variant="secondary">Verified</Badge>}</p>
                <p className="break-all text-xs text-muted-foreground">{app?.clientId} · {app?.redirectUris?.join(", ")}</p>
              </div>
              <Button variant="outline" size="sm" disabled={trust.isPending}
                      onClick={() => trust.mutate({ appId: app?.id ?? "", trusted: !app?.trusted }, {
                        onSuccess: () => toast.success(app?.trusted ? `${app?.name} isn't verified any more` : `${app?.name} is verified`),
                        onError: (e) => toast.error(e.message),
                      })}>
                {app?.trusted ? "Remove Verified" : "Mark as Verified"}
              </Button>
            </li>
          ))}
        </ul>
      )}
    </>
  );
}
