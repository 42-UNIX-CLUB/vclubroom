import { MonitorIcon, MoonIcon, SunIcon } from "lucide-react";
import { type ThemePreference, useThemeStore } from "@/shared/lib/theme";
import { cn } from "@/shared/lib/utils";

const OPTIONS: { value: ThemePreference; label: string; Icon: typeof SunIcon }[] = [
  { value: "light", label: "Light", Icon: SunIcon },
  { value: "dark", label: "Dark", Icon: MoonIcon },
  { value: "system", label: "System", Icon: MonitorIcon },
];

/** Light, Dark or System (follows the device). */
export function ThemeToggle() {
  const preference = useThemeStore((state) => state.preference);
  const setPreference = useThemeStore((state) => state.setPreference);
  return (
    <div className="space-y-2">
      <div role="radiogroup" aria-label="Theme" className="inline-flex gap-1 rounded-md bg-muted p-1">
        {OPTIONS.map(({ value, label, Icon }) => (
          <button
            key={value}
            type="button"
            role="radio"
            aria-checked={preference === value}
            onClick={() => setPreference(value)}
            className={cn(
              "inline-flex min-h-9 items-center gap-2 rounded-sm px-3 text-sm font-semibold text-muted-foreground transition-colors",
              "focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring",
              preference === value && "bg-card text-foreground shadow-[0_0_0_1px_var(--border)]",
            )}
          >
            <Icon aria-hidden="true" className="size-4" />
            {label}
          </button>
        ))}
      </div>
      <p className="text-sm text-muted-foreground">
        {preference === "system" ? "Follows your device." : preference === "dark" ? "Night shift, all day." : "Lights on."}
      </p>
    </div>
  );
}
