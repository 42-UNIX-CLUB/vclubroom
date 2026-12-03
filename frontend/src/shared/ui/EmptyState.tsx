import type { LucideIcon } from "lucide-react";
import type { ReactNode } from "react";
import { Duck, type DuckPose } from "./Duck";

/**
 * Friendly placeholder for empty lists, missing pages and errors: a duck pose (or an icon), a short title,
 * one sentence and at most one action. Show one duck per screen.
 */
export function EmptyState({ icon: Icon, pose, title, description, action }: {
  icon?: LucideIcon;
  /** Duck pose instead of the icon: clipboard (something to fill), nap (nothing new), confused (errors), idle. */
  pose?: DuckPose;
  title: string;
  description?: ReactNode;
  action?: ReactNode;
}) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 rounded-xl border border-dashed p-10 text-center">
      {pose ? <Duck pose={pose} size={80} /> : Icon && <Icon className="size-8 text-muted-foreground" aria-hidden="true" />}
      <h2 className={pose ? "font-display text-[28px] leading-none font-normal" : "text-lg font-semibold"}>{title}</h2>
      {description && <p className="max-w-md text-sm text-muted-foreground">{description}</p>}
      {action}
    </div>
  );
}
