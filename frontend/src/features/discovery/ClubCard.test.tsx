import { cleanup, render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { afterEach, describe, expect, it } from "vitest";
import { ClubCard } from "./ClubCard";
import type { ClubCardData } from "./api";

const club = { slug: "chess", name: "Chess Club", category: "Games", memberCount: 3, status: "ACTIVE" } as ClubCardData;

afterEach(cleanup);

describe("ClubCard", () => {
  it("shows the tagline when there is one", () => {
    render(<MemoryRouter><ClubCard club={{ ...club, tagline: "Blitz on Fridays" }} /></MemoryRouter>);
    expect(screen.getByText("Blitz on Fridays")).toBeTruthy();
  });

  it("shows no placeholder to visitors when there is no tagline", () => {
    render(<MemoryRouter><ClubCard club={club} /></MemoryRouter>);
    expect(screen.queryByText(/tagline/i)).toBeNull();
    expect(screen.getByText("3 members")).toBeTruthy();
  });
});
