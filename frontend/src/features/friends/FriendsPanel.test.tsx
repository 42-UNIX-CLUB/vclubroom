import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { cleanup, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { afterEach, describe, expect, it, vi } from "vitest";
import { api } from "@/shared/api/client";
import { FriendsPanel } from "./FriendsPanel";

vi.mock("@/shared/api/client", () => ({ api: { GET: vi.fn(), POST: vi.fn(), DELETE: vi.fn() } }));
vi.mock("sonner", () => ({ toast: { success: vi.fn(), error: vi.fn() } }));

const ada = { id: "u-ada", login: "ada", displayName: "Ada" };
const bob = { id: "u-bob", login: "bob", displayName: "Bob" };
const cy = { id: "u-cy", login: "cy", displayName: "Cy" };

function renderWith(friends: object[], requests: object) {
  vi.mocked(api.GET).mockImplementation(((path: string) =>
    Promise.resolve({ data: path === "/api/me/friends" ? friends : requests })) as never);
  vi.mocked(api.POST).mockResolvedValue({} as never);
  vi.mocked(api.DELETE).mockResolvedValue({} as never);
  render(<QueryClientProvider client={new QueryClient()}><MemoryRouter><FriendsPanel /></MemoryRouter></QueryClientProvider>);
}

afterEach(() => {
  cleanup();
  vi.clearAllMocks();
});

describe("FriendsPanel (E26-S01)", () => {
  it("lists requests for me, my friends and the requests I sent, each with its actions", async () => {
    renderWith([{ person: ada, since: "2026-12-01T10:00:00Z" }],
      { received: [{ id: "r1", person: bob, sentAt: "2026-12-01T10:00:00Z" }], sent: [{ id: "r2", person: cy, sentAt: "2026-12-01T10:00:00Z" }] });

    const forMe = await screen.findByRole("list", { name: "Friend requests for you" });
    expect(within(forMe).getByRole("link", { name: "Bob" }).getAttribute("href")).toBe("/u/bob");
    expect(within(screen.getByRole("list", { name: "Your friends" })).getByRole("link", { name: "Ada" })).toBeTruthy();

    fireEvent.click(within(forMe).getByRole("button", { name: "Accept" }));
    await waitFor(() => expect(api.POST).toHaveBeenCalledWith("/api/me/friend-requests/{requestId}/accept", { params: { path: { requestId: "r1" } } }));
    fireEvent.click(within(screen.getByRole("list", { name: "Friend requests you sent" })).getByRole("button", { name: "Cancel" }));
    await waitFor(() => expect(api.DELETE).toHaveBeenCalledWith("/api/me/friend-requests/{requestId}", { params: { path: { requestId: "r2" } } }));
  });

  it("says how to add friends when there are none, and hides empty request lists", async () => {
    renderWith([], { received: [], sent: [] });
    expect(await screen.findByText(/No friends yet/)).toBeTruthy();
    expect(screen.queryByRole("list", { name: "Friend requests for you" })).toBeNull();
    expect(screen.queryByRole("list", { name: "Friend requests you sent" })).toBeNull();
  });
});
