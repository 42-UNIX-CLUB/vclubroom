import { describe, expect, it } from "vitest";
import { eventPrep, gameJam, readingPlan, thirtyDays } from "./templates";

const today = new Date(2026, 11, 1);           // 1 December 2026

describe("goal templates (E36-S03)", () => {
  it("spreads a book's chapters evenly up to the end date", () => {
    const plan = readingPlan("Dune", 20, "2026-12-21", today);
    expect(plan.kind).toBe("MILESTONES");
    expect(plan.items).toHaveLength(12);
    expect(plan.items[0]).toEqual({ title: "Chapter 1", dueOn: "2026-12-03" });
    expect(plan.items.at(-1)).toEqual({ title: "Chapters 19–20", dueOn: "2026-12-21" });
    expect(readingPlan("Short", 3, "2026-12-10", today).items.map((i) => i.title)).toEqual(["Chapter 1", "Chapter 2", "Chapter 3"]);
  });

  it("fills the other three", () => {
    expect(gameJam(today).items.at(-1)).toEqual({ title: "Submit", dueOn: "2026-12-07" });
    expect(thirtyDays()).toMatchObject({ kind: "CHALLENGE", cadence: "DAILY", items: [] });
    expect(eventPrep("2026-12-21", today).items.at(-1)).toEqual({ title: "Set up on the day", dueOn: "2026-12-21" });
  });
});
