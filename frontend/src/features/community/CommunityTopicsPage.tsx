import { useState } from "react";
import { toast } from "sonner";
import { Button } from "@/shared/ui/button";
import { Input } from "@/shared/ui/input";
import { PageHeader } from "@/shared/ui/PageHeader";
import { Skeleton } from "@/shared/ui/skeleton";
import { useAdminTopics, useSaveTopic } from "./api";

/** Admin › Community (E32-S01): the Community tab's topics; add, rename and archive them. */
export function CommunityTopicsPage() {
  const { data: topics, isPending } = useAdminTopics();
  const save = useSaveTopic();
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const onError = (e: Error) => toast.error(e.message);
  return (
    <>
      <PageHeader title="Community" level={2} description="The topics of the feed's Community tab, where everyone can post." />
      <form className="mb-6 flex max-w-2xl flex-wrap items-end gap-2"
            onSubmit={(e) => {
              e.preventDefault();
              save.mutate({ name, description }, { onSuccess: () => { setName(""); setDescription(""); }, onError });
            }}>
        <Input aria-label="New topic's name" placeholder="New topic" value={name} maxLength={40} onChange={(e) => setName(e.target.value)} className="w-40" />
        <Input aria-label="Its description" placeholder="Description (optional)" value={description} maxLength={200}
               onChange={(e) => setDescription(e.target.value)} className="min-w-48 flex-1" />
        <Button type="submit" disabled={!name.trim() || save.isPending}>Add topic</Button>
      </form>
      {isPending ? <Skeleton className="h-32 max-w-2xl" /> : (
        <ul aria-label="Topics" className="max-w-2xl divide-y rounded-xl border">
          {(topics ?? []).map((t) => (
            <li key={t.id} className="flex flex-wrap items-center justify-between gap-2 p-3 text-sm">
              <div className="min-w-0">
                <p className="font-medium">{t.name} {t.archived && <span className="text-xs text-muted-foreground">(archived)</span>}</p>
                {t.description && <p className="text-muted-foreground">{t.description}</p>}
              </div>
              <Button variant="outline" size="sm" disabled={save.isPending}
                      onClick={() => save.mutate({ id: t.id, archived: !t.archived }, { onError })}>
                {t.archived ? "Restore" : "Archive"}
              </Button>
            </li>
          ))}
        </ul>
      )}
    </>
  );
}
