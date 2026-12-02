import { cleanup, render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { afterEach, describe, expect, it } from "vitest";
import { ClubCard } from "./ClubCard";

afterEach(cleanup);

describe("ClubCard (E30-S03)", () => {
  it("marks the community club as official, and no other", () => {
    render(<MemoryRouter>
      <ClubCard club={{ clubId: "c1", slug: "community", name: "Community", status: "ACTIVE", official: true }} />
      <ClubCard club={{ clubId: "c2", slug: "chess", name: "Chess", status: "ACTIVE", official: false }} />
    </MemoryRouter>);
    expect(screen.getAllByText("Official")).toHaveLength(1);
    expect(screen.getByRole("link", { name: /Community/ }).textContent).toContain("Official");
  });
});
