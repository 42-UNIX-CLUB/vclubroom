import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router";
import { afterEach, describe, expect, it, vi } from "vitest";
import { CalendarView } from "./CalendarView";

afterEach(cleanup);

describe("CalendarView on FullCalendar 7 (E29-S03)", () => {
  it("shows our buttons, marks events you go to, and opens an event or a goal", async () => {
    const onRange = vi.fn();
    const today = new Date();
    const at = (h: number) => new Date(today.getFullYear(), today.getMonth(), today.getDate(), h).toISOString();
    render(
      <MemoryRouter initialEntries={["/calendar"]}>
        <Routes>
          <Route path="/calendar" element={<CalendarView showClub={false} onRangeChange={onRange}
            items={[{ id: "e1", title: "Chess night", start: at(18), end: at(20), myRsvp: "GOING", status: "SCHEDULED" }]}
            deadlines={[{ id: "i1", title: "Dune: Chapters 1–5", date: today.toISOString().slice(0, 10), link: "/c/books/goals/g1" }]} />} />
          <Route path="/events/:id" element={<p>event page</p>} />
          <Route path="/c/books/goals/g1" element={<p>goal page</p>} />
        </Routes>
      </MemoryRouter>,
    );
    // v7 names its buttons for screen readers ("This Month", "Month view"); our labels are the visible text.
    expect((await screen.findByRole("button", { name: "This Month" })).textContent).toContain("Today");
    expect(screen.getByRole("tab", { name: "Month view" }).textContent).toContain("Month");      // views are tabs in v7
    await waitFor(() => expect(onRange).toHaveBeenCalled());
    const event = await screen.findByText(/✓ Chess night/);
    expect(screen.getByText("Due: Dune: Chapters 1–5")).toBeTruthy();
    fireEvent.click(event);
    expect(await screen.findByText("event page")).toBeTruthy();
  });
});
