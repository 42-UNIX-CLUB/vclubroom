import { useState } from "react";
import { toast } from "sonner";
import { Button } from "@/shared/ui/button";
import {
  Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle,
} from "@/shared/ui/dialog";

/**
 * "Are you sure?" for something hard to undo. It stays open while confirm runs, closes when it succeeds, and shows
 * the error otherwise.
 */
export function ConfirmDialog({ open, title, description, confirmLabel, onConfirm, onClose, withReason = false }: {
  open: boolean;
  title: string;
  description: string;
  confirmLabel: string;
  onConfirm: (reason?: string) => Promise<unknown>;
  onClose: () => void;
  /** U-21: asks why, for the audit log, and won't confirm without it. */
  withReason?: boolean;
}) {
  const [busy, setBusy] = useState(false);
  const [reason, setReason] = useState("");

  async function confirm() {
    setBusy(true);
    try {
      await onConfirm(withReason ? reason.trim() : undefined);
      setReason("");
      onClose();
    } catch (error) {
      toast.error((error as Error).message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Dialog open={open} onOpenChange={(next) => { if (!next) onClose(); }}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{title}</DialogTitle>
          <DialogDescription>{description}</DialogDescription>
        </DialogHeader>
        {withReason && (
          <div className="grid gap-1 text-sm">
            <label htmlFor="confirm-reason">Reason (only admins see it)</label>
            <textarea id="confirm-reason" rows={2} maxLength={300} placeholder="Why?" value={reason} onChange={(e) => setReason(e.target.value)}
                      aria-describedby="confirm-reason-hint" className="rounded-md border bg-background px-2 py-1" />
            <span id="confirm-reason-hint" className="text-xs text-muted-foreground">Goes in the audit log.</span>
          </div>
        )}
        <DialogFooter>
          <Button variant="ghost" onClick={onClose}>Cancel</Button>
          <Button variant="destructive" disabled={busy || (withReason && !reason.trim())} onClick={() => void confirm()}>{confirmLabel}</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
