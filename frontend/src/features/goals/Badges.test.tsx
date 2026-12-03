import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { afterEach, describe, expect, it, vi } from "vitest";
import { api } from "@/shared/api/client";
import { SystemRow } from "@/shared/ui/SystemRow";
import { BadgeList, BadgeSettings } from "./BadgeList";

vi.mock("@/shared/api/client", () => ({ api: { GET: vi.fn(), PUT: vi.fn() } }));

afterEach(() => {
  cleanup();
  vi.clearAllMocks();
});

function wrap(node: React.ReactNode) {
  render(<QueryClientProvider client={new QueryClient()}><MemoryRouter>{node}</MemoryRouter></QueryClientProvider>);
}

describe("Badges and system rows (E36-S03)", () => {
  it("lists badges with words next to the art, per club", async () => {
    vi.mocked(api.GET).mockResolvedValue({ data: { badges: [
      { kind: "FINISHER", clubId: "c1", clubSlug: "chess", clubName: "Chess Club" },
      { kind: "EARLY_BIRD", clubId: "c1", clubSlug: "chess", clubName: "Chess Club" },
    ] } } as never);
    wrap(<BadgeList userId="u1" />);
    expect(await screen.findByText("Finished 5 goals in Chess Club")).toBeTruthy();
    expect(screen.getByText("Early bird")).toBeTruthy();
    expect(screen.getAllByRole("link", { name: "Chess Club" })).toHaveLength(2);
  });

  it("shows nothing without badges, and the setting saves", async () => {
    vi.mocked(api.GET).mockResolvedValue({ data: { shown: true, badges: [] } } as never);
    vi.mocked(api.PUT).mockResolvedValue({ data: { shown: false, badges: [] } } as never);
    wrap(<><BadgeList userId="me" /><BadgeSettings userId="me" /></>);
    const toggle = await screen.findByRole("switch");
    expect(screen.queryByText("Badges")).toBeNull();
    fireEvent.click(toggle);
    await waitFor(() => expect(api.PUT).toHaveBeenCalledWith("/api/me/badges/settings", { body: { shown: false } }));
  });

  it("a system row names the person, with an icon and no actions", () => {
    wrap(<SystemRow kind="GOAL_FINISHED" person={{ login: "ana", displayName: "Ana" }} body="finished Read Dune" />);
    expect(screen.getByRole("link", { name: "Profile of Ana" })).toBeTruthy();
    expect(screen.getByText(/finished Read Dune/)).toBeTruthy();
    expect(screen.queryByRole("button")).toBeNull();
  });
});
