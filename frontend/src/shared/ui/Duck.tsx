import { cn } from "cn";

export type DuckPose = "idle" | "hop" | "nap" | "confused" | "clipboard";

/**
 * The Clubroom duck, a pixel sprite (public/duck/*.svg). Decorative: always next to words that say the same thing.
 * Use whole multiples of 20 px so the pixels stay crisp.
 */
export function Duck({ pose = "idle", size = 60, className }: { pose?: DuckPose; size?: number; className?: string }) {
  return (
    <img
      src={`/duck/${pose}.svg`}
      alt=""
      width={size}
      height={size}
      className={cn("[image-rendering:pixelated] select-none", className)}
      draggable={false}
    />
  );
}
