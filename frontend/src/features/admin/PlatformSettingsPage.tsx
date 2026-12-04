import { useState } from "react";
import { toast } from "sonner";
import { Button } from "@/shared/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/shared/ui/dialog";
import { PageHeader } from "@/shared/ui/PageHeader";
import { Textarea } from "@/shared/ui/textarea";
import { useFortyTwoLoginsSetting, useSwitchFortyTwoLogins } from "./api";

type Mode = "SHOWN" | "HIDDEN";

/** /admin/settings (U-15): platform-wide choices. Copy: design lead. */
export function PlatformSettingsPage() {
  const { data } = useFortyTwoLoginsSetting();
  const switchTo = useSwitchFortyTwoLogins();
  const [asking, setAsking] = useState<Mode | null>(null);
  if (!data) return null;

  const options: { mode: Mode; label: string; hint: string }[] = [
    { mode: "SHOWN", label: "Shown to everyone", hint: "People can't hide their 42 login." },
    { mode: "HIDDEN", label: "Hidden unless the person shows it", hint: "Profiles show the Clubroom name. Each person can show their 42 login in Settings." },
  ];

  return (
    <>
      <PageHeader title="Settings" level={2} description="Choices that apply to everyone." />
      <fieldset className="max-w-xl space-y-3">
        <legend className="mb-2 text-lg font-bold">42 logins on profiles</legend>
        {options.map((o) => (
          <label key={o.mode} className="flex min-h-11 cursor-pointer items-start gap-3 rounded-xl border p-3 text-sm has-checked:border-primary">
            <input type="radio" name="ft-logins" className="mt-0.5 size-4 accent-primary" checked={data.mode === o.mode}
                   onChange={() => { if (data.mode !== o.mode) setAsking(o.mode); }} />
            <span><span className="font-medium">{o.label}</span><br /><span className="text-muted-foreground">{o.hint}</span></span>
          </label>
        ))}
      </fieldset>
      {asking && <SwitchDialog mode={asking} toRename={data.toRename} onClose={() => setAsking(null)}
        onConfirm={async (reason) => {
          await switchTo.mutateAsync({ mode: asking, reason });
          toast.success(asking === "HIDDEN" ? "42 logins are hidden." : "42 logins show again.");
        }} />}
    </>
  );
}

/** The confirm step, with the reason that goes in the audit log. */
function SwitchDialog({ mode, toRename, onConfirm, onClose }: {
  mode: Mode; toRename: number; onConfirm: (reason: string) => Promise<void>; onClose: () => void;
}) {
  const [reason, setReason] = useState("");
  const [busy, setBusy] = useState(false);
  async function confirm() {
    setBusy(true);
    try {
      await onConfirm(reason.trim());
      onClose();
    } catch (error) {
      toast.error((error as Error).message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <Dialog open onOpenChange={(open) => { if (!open) onClose(); }}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{mode === "HIDDEN" ? "Hide 42 logins for everyone?" : "Show 42 logins for everyone?"}</DialogTitle>
          <DialogDescription>{mode === "HIDDEN"
            ? `${toRename === 1 ? "1 person whose Clubroom name is their 42 login gets" : `${toRename} people whose Clubroom name is their 42 login get`} one made from their display name, like ana.lopes. They can change it. Old profile links like /u/alopes stop working. You can switch back any time.`
            : "Every 42 login shows on profiles again, and people can't hide theirs. Clubroom names stay."}</DialogDescription>
        </DialogHeader>
        <div className="grid gap-1 text-sm">
          <label htmlFor="switch-reason">Reason (only admins see it)</label>
          <Textarea id="switch-reason" rows={2} maxLength={300} placeholder="Why?" value={reason} onChange={(e) => setReason(e.target.value)} />
        </div>
        <DialogFooter>
          <Button variant="ghost" onClick={onClose}>Cancel</Button>
          <Button variant="primary" disabled={busy || !reason.trim()} onClick={() => void confirm()}>
            {mode === "HIDDEN" ? "Hide 42 logins" : "Show 42 logins"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
