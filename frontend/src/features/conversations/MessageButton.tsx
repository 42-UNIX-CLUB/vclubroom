import { MessageCircleIcon } from "lucide-react";
import { useNavigate } from "react-router";
import { toast } from "sonner";
import { Button } from "@/shared/ui/button";
import { useCanMessage, useStartConversation } from "./api";

/** On a profile (E27-S02): shown only when this person would accept a message from me. */
export function MessageButton({ userId }: { userId: string }) {
  const { data: allowed } = useCanMessage(userId);
  const start = useStartConversation();
  const navigate = useNavigate();
  if (allowed !== true) return null;
  return (
    <Button variant="outline" size="sm" disabled={start.isPending}
            onClick={() => start.mutate({ userIds: [userId] }, { onSuccess: (c) => navigate(`/messages/${c.id}`), onError: (e) => toast.error(e.message) })}>
      <MessageCircleIcon aria-hidden="true" /> Message
    </Button>
  );
}
