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
    expect(await screen.findByText(/aren't emailed\. Security alerts and support replies still are\./)).toBeTruthy();
    fireEvent.click(screen.getByRole("button", { name: "Turn off Busy" }));
    await waitFor(() => expect(api.PUT).toHaveBeenCalledWith("/api/me/status", { body: { mode: "AUTO", text: "Exams" } }));
  });

  it("shows nothing when not Busy", async () => {
    const { container } = renderWith("AUTO");
    await waitFor(() => expect(api.GET).toHaveBeenCalled());
    expect(container.textContent).toBe("");
  });
});
