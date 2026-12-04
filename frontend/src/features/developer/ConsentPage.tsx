import { useState } from "react";
import { useSearchParams } from "react-router";
import { loadPage } from "@/shared/lib/loadPage";
import { Button } from "@/shared/ui/button";
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/shared/ui/card";
import { FullPageSpinner } from "@/shared/ui/FullPageSpinner";
import { answerConsent, useConsentRequest } from "./api";
import { consentLine } from "./scopes";
import { BadgeCheckIcon, CheckIcon } from "lucide-react";
import { ClubAvatar } from "@/shared/ui/ClubAvatar";

function hostOf(url: string): string {
  try {
    return new URL(url).host;
  } catch {
    return url;
  }
}

/**
 * /oauth/consent (E20-S05; U-23, Discord's pattern): an app asks to use Virtual Clubroom as you. One plain line per
 * thing it asks for, its Verified mark when admins checked it, and all or nothing: Authorize or Cancel (signing in is
 * what the app is for, E31-S01). Consent is remembered per app and set of scopes; it's asked again only for new ones.
 */
export function ConsentPage() {
  const [params] = useSearchParams();
  const clientId = params.get("client_id") ?? "";
  const state = params.get("state") ?? "";
  const { data: request, isPending, isError } = useConsentRequest(clientId, params.get("scope") ?? "");
  const [busy, setBusy] = useState(false);
  const [failure, setFailure] = useState<string | null>(null);

  if (!clientId || !state) {
    return <Notice>This page is part of signing in to an app. Start again from the app.</Notice>;
  }
  if (isPending) return <FullPageSpinner />;
  if (isError || !request) return <Notice>This app doesn't exist any more.</Notice>;

  const scopes = request.scopes ?? [];
  const lines = scopes.map((scope) => ({ scope, text: consentLine(scope, request.fortyTwoLogin) })).filter((l) => l.text);

  async function answer(chosen: string[]) {
    setBusy(true);
    setFailure(null);
    try {
      loadPage(await answerConsent(clientId, state, chosen));
    } catch (error) {
      setFailure((error as Error).message);
      setBusy(false);
    }
  }

  return (
    <div className="mx-auto max-w-md py-10">
      <Card>
        <CardHeader className="items-center text-center">
          <ClubAvatar name={request.name ?? ""} size="lg" />
          <CardTitle className="flex items-center justify-center gap-1.5">
            {request.name}
            {request.verified && (
              <span className="inline-flex items-center gap-1 text-sm font-normal text-muted-foreground">
                <BadgeCheckIcon aria-hidden="true" className="size-4 text-primary" /> Verified
              </span>
            )}
          </CardTitle>
          <CardDescription>
            Made by {request.ownerName}
            {request.homepageUrl && (
              <> · <a href={request.homepageUrl} target="_blank" rel="noopener noreferrer" className="underline">
                {hostOf(request.homepageUrl)}</a></>
            )}
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-4 text-sm">
          {request.description && <p>{request.description}</p>}
          <div>
            <p className="mb-2 font-medium">{request.name} wants to:</p>
            <ul className="space-y-2">
              {lines.map((l) => (
                <li key={l.scope} className="flex items-start gap-2">
                  <CheckIcon aria-hidden="true" className="mt-0.5 size-4 shrink-0 text-primary" />
                  <span>{l.text}</span>
                </li>
              ))}
            </ul>
          </div>
          <p className="text-muted-foreground">You can remove its access any time in Settings › Connected apps.</p>
          {failure && <p role="alert" className="text-destructive">{failure}</p>}
        </CardContent>
        <CardFooter className="justify-end gap-2">
          <Button variant="ghost" disabled={busy} onClick={() => void answer([])}>Cancel</Button>
          <Button disabled={busy || scopes.length === 0} onClick={() => void answer(scopes)}>Authorize</Button>
        </CardFooter>
      </Card>
    </div>
  );
}

function Notice({ children }: { children: string }) {
  return <p className="mx-auto max-w-md py-10 text-sm">{children}</p>;
}
