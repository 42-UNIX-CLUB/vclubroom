import { PenSquareIcon } from "lucide-react";
import { useState } from "react";
import { useNavigate } from "react-router";
import { toast } from "sonner";
import { useFriends } from "@/features/friends";
import { Button } from "@/shared/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/shared/ui/dialog";
import { useStartConversation } from "./api";

/** New message (E27-S02): pick one of my friends. Club members who accept messages are reached from their profile. */
export function NewMessageButton() {
  const [open, setOpen] = useState(false);
  const { data: friends } = useFriends();
  const start = useStartConversation();
  const navigate = useNavigate();
  const list = Array.isArray(friends) ? friends : [];
  return (
    <>
      <Button size="sm" onClick={() => setOpen(true)}><PenSquareIcon aria-hidden="true" /> New message</Button>
      <Dialog open={open} onOpenChange={setOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>New message</DialogTitle>
            <DialogDescription>Choose a friend. To message a member of one of your clubs, open their profile.</DialogDescription>
          </DialogHeader>
          {list.length === 0 ? <p className="text-sm text-muted-foreground">No friends yet. You can send a friend request from someone's profile.</p> : (
            <ul aria-label="Friends" className="max-h-80 divide-y overflow-y-auto rounded-lg border">
              {list.map((f) => (
                <li key={f.person?.id}>
                  <button type="button" disabled={start.isPending} className="w-full p-3 text-left text-sm hover:bg-accent disabled:opacity-50"
                          onClick={() => start.mutate(f.person?.id ?? "", {
                            onSuccess: (c) => { setOpen(false); navigate(`/messages/${c.id}`); },
                            onError: (e) => toast.error(e.message),
                          })}>
                    {f.person?.displayName ?? f.person?.login}
                  </button>
                </li>
              ))}
            </ul>
          )}
        </DialogContent>
      </Dialog>
    </>
  );
}
