/**
 * Profile accents (E32-S09), stored by name (backend ProfileLook.ACCENTS); values from the visual design, each AA:
 * fill behind white text, text on light surfaces, text on dark surfaces. Retune here; names need a backend change.
 */
export const ACCENTS = {
  duck: { label: "Duck", fill: "#8A6400", light: "#7A5800", dark: "#FFD23F" },
  signal: { label: "Signal", fill: "#3A5BFF", light: "#2F4BE0", dark: "#8FA6FF" },
  violet: { label: "Violet", fill: "#7048E8", light: "#6438D8", dark: "#B9A2FF" },
  pink: { label: "Pink", fill: "#C2257D", light: "#B01F70", dark: "#FF8DCF" },
  coral: { label: "Coral", fill: "#C8402E", light: "#B53826", dark: "#FF9A8A" },
  teal: { label: "Teal", fill: "#0F7F86", light: "#0B6F75", dark: "#5CE1E6" },
  green: { label: "Green", fill: "#1E7F4F", light: "#18703F", dark: "#5EE39F" },
  slate: { label: "Slate", fill: "#4A5578", light: "#3F4A6B", dark: "#AEB8D8" },
} as const;

export type AccentName = keyof typeof ACCENTS;

export const DEFAULT_ACCENT: AccentName = "slate";

export function accentOf(name?: string | null) {
  return ACCENTS[(name && name in ACCENTS ? name : DEFAULT_ACCENT) as AccentName];
}
