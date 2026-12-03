/**
 * The duck hops and pixel confetti bursts for finishing something (E36-S03, E34-S08): ~20 square bits that fall and fade in 600 ms. Never blocks clicks
 * (pointer-events: none), never flashes (each bit keeps one colour), and does nothing with reduced motion: the toast
 * that comes with it is enough.
 */
const COLOURS = ["var(--color-duck)", "var(--color-duck-shade)", "var(--color-accent-duck)", "var(--color-on-duck-soft)"];
const DURATION = 600;

export function celebrate(origin?: { x: number; y: number }) {
  if (typeof window === "undefined" || typeof document === "undefined") return;
  if (window.matchMedia?.("(prefers-reduced-motion: reduce)").matches) return;
  const layer = document.createElement("div");
  layer.setAttribute("aria-hidden", "true");
  layer.style.cssText = "position:fixed;inset:0;pointer-events:none;z-index:60;overflow:hidden";
  const x = origin?.x ?? window.innerWidth / 2;
  const y = origin?.y ?? window.innerHeight / 3;
  for (let i = 0; i < 20; i++) {
    const bit = document.createElement("span");
    const size = 4 + (i % 3) * 2;
    bit.style.cssText = `position:absolute;left:${x}px;top:${y}px;width:${size}px;height:${size}px;background:${COLOURS[i % COLOURS.length]};image-rendering:pixelated`;
    layer.appendChild(bit);
    const angle = (Math.PI * 2 * i) / 20;
    const distance = 40 + (i * 37) % 60;
    bit.animate?.([
      { transform: "translate(0, 0)", opacity: 1 },
      { transform: `translate(${Math.round(Math.cos(angle) * distance)}px, ${Math.round(Math.sin(angle) * distance + 50)}px)`, opacity: 0 },
    ], { duration: DURATION, easing: "steps(6, end)", fill: "forwards" });
  }
  // The duck hops up from where it happened, in four frames, and is gone with the confetti.
  const duck = document.createElement("img");
  duck.src = "/duck/hop.svg";
  duck.alt = "";
  duck.style.cssText = `position:absolute;left:${x - 24}px;top:${y - 56}px;width:48px;height:48px;image-rendering:pixelated`;
  layer.appendChild(duck);
  duck.animate?.([
    { transform: "translateY(0)", opacity: 1 },
    { transform: "translateY(-24px)", opacity: 1, offset: 0.5 },
    { transform: "translateY(0)", opacity: 0 },
  ], { duration: DURATION, easing: "steps(4, end)", fill: "forwards" });
  document.body.appendChild(layer);
  window.setTimeout(() => layer.remove(), DURATION + 50);
}
