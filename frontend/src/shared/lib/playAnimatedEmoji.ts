import { useSyncExternalStore } from "react";

/**
 * "Play animated emoji" (E39-S02, Settings › Appearance): on by default, off by default when the device prefers reduced
 * motion. Once someone changes it, their choice wins. Kept in this browser.
 */
const KEY = "clubroom:play-animated-emoji";
const listeners = new Set<() => void>();

function reducedMotion(): boolean {
  return typeof window !== "undefined" && !!window.matchMedia?.("(prefers-reduced-motion: reduce)").matches;
}

export function playAnimatedEmoji(): boolean {
  const chosen = typeof localStorage === "undefined" ? null : localStorage.getItem(KEY);
  return chosen === null ? !reducedMotion() : chosen === "on";
}

export function setPlayAnimatedEmoji(on: boolean) {
  localStorage.setItem(KEY, on ? "on" : "off");
  listeners.forEach((l) => l());
}

export function usePlayAnimatedEmoji(): boolean {
  return useSyncExternalStore((l) => { listeners.add(l); return () => listeners.delete(l); }, playAnimatedEmoji, () => true);
}
