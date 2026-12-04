import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import { api } from "@/shared/api/client";
import { BusyBanner } from "./BusyBanner";

vi.mock("@/shared/api/client", () => ({ api: { GET: vi.fn(), PUT: vi.fn() } }));
vi.mock("sonner", () => ({ toast: { error: vi.fn() } }));

afterEach(() => { cleanup(); vi.clearAllMocks(); });

function renderWith(mode: string) {
  vi.mocked(api.GET).mockResolvedValue({ data: { mode, text: "Exams" } } as never);
  vi.mocked(api.PUT).mockResolvedValue({ data: { mode: "AUTO", text: "Exams" } } as never);
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(<QueryClientProvider client={client}><BusyBanner /></QueryClientProvider>);
}

describe("BusyBanner", () => {
  it("says what Busy does to email and turns it off, keeping the custom status", async () => {
    renderWith("BUSY");
    expect(await screen.findByText(/You're Busy until you turn it off\./)).toBeTruthy();
    expect(screen.getByText(/Security alerts, support replies and reminders for events you're going to still are\./)).toBeTruthy();
    fireEvent.click(screen.getByRole("button", { name: "Turn off Busy" }));
    await waitFor(() => expect(api.PUT).toHaveBeenCalledWith("/api/me/status", { body: { mode: "AUTO", text: "Exams" } }));
  });

  it("says when Busy ends", async () => {
    const soon = new Date(Date.now() + 60 * 60_000);
    vi.mocked(api.GET).mockResolvedValue({ data: { mode: "BUSY", busyUntil: soon.toISOString() } } as never);
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
    render(<QueryClientProvider client={client}><BusyBanner /></QueryClientProvider>);
    expect(await screen.findByText(/You're Busy until \d\d:\d\d/)).toBeTruthy();
  });

  it("shows nothing when not Busy", async () => {
    const { container } = renderWith("AUTO");
    await waitFor(() => expect(api.GET).toHaveBeenCalled());
    expect(container.textContent).toBe("");
  });
});
