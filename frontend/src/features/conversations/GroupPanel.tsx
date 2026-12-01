import { UsersIcon } from "lucide-react";
import { useState } from "react";
import { useNavigate } from "react-router";
import { toast } from "sonner";
import { useFriends } from "@/features/friends";
import { Button } from "@/shared/ui/button";
import { ConfirmDialog } from "@/shared/ui/ConfirmDialog";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/shared/ui/dialog";
import { Input } from "@/shared/ui/input";
import { PersonLink } from "@/shared/ui/PersonLink";
import { type Conversation, useGroupAction } from "./api";

/**
 * A group's people (E27-S03): anyone adds a friend, whoever started it removes people, anyone renames it or leaves.
 * The server checks each of these too.
 */
export function GroupPanel({ conversation, meId }: { conversation: Conversation; meId?: string }) {
  const id = conversation.id ?? "";
  const [open, setOpen] = useState(false);
  const [leaving, setLeaving] = useState(false);
  const [title, setTitle] = useState(conversation.title ?? "");
  const act = useGroupAction(id);
  const { data: friends } = useFriends();
  const navigate = useNavigate();
  const people = conversation.people ?? [];
  const inIt = new Set(people.map((p) => p.id));
  const addable = (Array.isArray(friends) ? friends : []).filter((f) => f.person?.id && !inIt.has(f.person.id));
  const creator = !!meId && conversation.createdBy === meId;
  const run = (action: Parameters<typeof act.mutate>[0], done: string) =>
    act.mutate(action, { onSuccess: () => toast.success(done), onError: (e) => toast.error(e.message) });

  return (
    <>
      <Button variant="outline" size="sm" onClick={() => setOpen(true)}><UsersIcon aria-hidden="true" /> People ({people.length + 1})</Button>
      <Dialog open={open} onOpenChange={setOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>People in this group</DialogTitle>
            <DialogDescription>New people see the conversation from when they're added.</DialogDescription>
          </DialogHeader>
          <form className="flex gap-2" onSubmit={(e) => { e.preventDefault(); run({ kind: "rename", title }, "Group renamed."); }}>
            <Input aria-label="Group name" placeholder="Group name" maxLength={80} value={title} onChange={(e) => setTitle(e.target.value)} />
            <Button type="submit" variant="outline" disabled={act.isPending || title === (conversation.title ?? "")}>Rename</Button>
          </form>
          <ul aria-label="People" className="divide-y rounded-lg border">
            <li className="p-3 text-sm">You{creator && " · started it"}</li>
            {people.map((p) => (
              <li key={p.id} className="flex items-center justify-between gap-3 p-3 text-sm">
                <span>
                  <PersonLink login={p.login} name={p.displayName ?? p.login} />
                  {p.id === conversation.createdBy && <span className="text-muted-foreground"> · started it</span>}
                </span>
                {creator && (
                  <Button variant="ghost" size="sm" disabled={act.isPending}
                          onClick={() => run({ kind: "remove", userId: p.id ?? "" }, `${p.displayName ?? p.login} was removed.`)}>Remove</Button>
                )}
              </li>
            ))}
          </ul>
          {addable.length > 0 && people.length + 1 < 20 && (
            <div className="space-y-2">
              <p className="text-sm font-medium">Add a friend</p>
              <ul aria-label="Friends to add" className="max-h-40 divide-y overflow-y-auto rounded-lg border">
                {addable.map((f) => (
                  <li key={f.person?.id} className="flex items-center justify-between gap-3 p-2 pl-3 text-sm">
                    {f.person?.displayName ?? f.person?.login}
                    <Button variant="ghost" size="sm" disabled={act.isPending}
                            onClick={() => run({ kind: "add", userId: f.person?.id ?? "" }, `${f.person?.displayName ?? "They"} joined.`)}>Add</Button>
                  </li>
                ))}
              </ul>
            </div>
          )}
          <Button variant="outline" className="text-destructive" onClick={() => setLeaving(true)}>Leave group</Button>
        </DialogContent>
      </Dialog>
      <ConfirmDialog open={leaving} title="Leave this group?" confirmLabel="Leave"
                     description="You won't see new messages. Someone in it can add you again."
                     onClose={() => setLeaving(false)}
                     onConfirm={() => act.mutateAsync({ kind: "remove", userId: meId ?? "" }).then(() => navigate("/messages"))} />
    </>
  );
}
