import { SendHorizontalIcon } from "lucide-react";
import { useState } from "react";
import { MediaPicker } from "@/features/media";
import { Button } from "@/shared/ui/button";
import { Textarea } from "@/shared/ui/textarea";
import { useEmojiAutocomplete } from "@/shared/ui/emojiAutocomplete";

/** Up to 4 attachments per message (the backend allows 10), like a post. */
const MAX_ATTACHMENTS = 4;

/** Enter sends, Shift+Enter starts a new line. A message needs text or an attachment, and waits for its uploads. */
export function MessageComposer({ onSend, onTyping }: { onSend: (body: string, mediaIds: string[]) => void; onTyping?: () => void }) {
  const [body, setBody] = useState("");
  const emoji = useEmojiAutocomplete<HTMLTextAreaElement>(body, setBody);     // E39-S03
  const [mediaIds, setMediaIds] = useState<string[]>([]);
  const [uploading, setUploading] = useState(false);
  const [pickerKey, setPickerKey] = useState(0);       // a new key empties the picker after sending
  const ready = (!!body.trim() || mediaIds.length > 0) && !uploading;

  function send() {
    if (!ready) return;
    onSend(body.trim(), mediaIds);
    setBody("");
    setMediaIds([]);
    setPickerKey((key) => key + 1);
  }

  return (
    <form className="space-y-2" onSubmit={(event) => { event.preventDefault(); send(); }}>
      {emoji.list}
      <div className="flex items-end gap-2">
        <Textarea
          {...emoji.fieldProps}
          aria-label="Write a message"
          placeholder="Write a message…"
          rows={1}
          className="min-h-10 resize-none"
          value={body}
          onChange={(event) => {
            setBody(event.target.value);
            if (event.target.value.trim()) onTyping?.();
          }}
          onKeyDown={(event) => {
            if (emoji.onKeyDown(event)) return;
            // Not while an input method is composing: there Enter confirms a character (Safari reports keyCode 229).
            if (event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing && event.keyCode !== 229) {
              event.preventDefault();
              send();
            }
          }}
        />
        <Button type="submit" size="icon" aria-label={uploading ? "Send (waiting for uploads)" : "Send"} disabled={!ready}>
          <SendHorizontalIcon />
        </Button>
      </div>
      <MediaPicker
        key={pickerKey}
        purpose="CHAT_ATTACHMENT"
        max={MAX_ATTACHMENTS}
        onChange={(ids, busy) => {
          setMediaIds(ids);
          setUploading(busy);
        }}
      />
    </form>
  );
}
