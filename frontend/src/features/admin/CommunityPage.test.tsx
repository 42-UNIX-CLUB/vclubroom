import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { afterEach, describe, expect, it, vi } from "vitest";
import { api } from "@/shared/api/client";
import { CommunityPage } from "./CommunityPage";

vi.mock("@/shared/api/client", () => ({ api: { GET: vi.fn(), POST: vi.fn() } }));
vi.mock("sonner", () => ({ toast: { success: vi.fn(), error: vi.fn() } }));

function renderPage() {
  render(<QueryClientProvider client={new QueryClient()}><MemoryRouter><CommunityPage /></MemoryRouter></QueryClientProvider>);
}

afterEach(() => {
  cleanup();
  vi.clearAllMocks();
});

describe("CommunityPage (E30-S03)", () => {
  it("offers to create the community club when there is none", async () => {
    vi.mocked(api.GET).mockResolvedValue({ data: undefined } as never);
    vi.mocked(api.POST).mockResolvedValue({ data: { id: "c1", slug: "community", name: "Community" } } as never);
    renderPage();
    fireEvent.click(await screen.findByRole("button", { name: "Create the community club" }));
    await waitFor(() => expect(api.POST).toHaveBeenCalledWith("/api/admin/community"));
  });

  it("links to it once created", async () => {
    vi.mocked(api.GET).mockResolvedValue({ data: { id: "c1", slug: "community", name: "Community" } } as never);
    renderPage();
    expect((await screen.findByRole("link", { name: "Community" })).getAttribute("href")).toBe("/c/community");
    expect(screen.queryByRole("button", { name: "Create the community club" })).toBeNull();
  });
});
