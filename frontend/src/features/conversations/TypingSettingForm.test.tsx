import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import { api } from "@/shared/api/client";
import { TypingSettingForm } from "./TypingSettingForm";

vi.mock("@/shared/api/client", () => ({ api: { GET: vi.fn(), PUT: vi.fn() } }));

afterEach(() => {
  cleanup();
  vi.clearAllMocks();
});

describe("TypingSettingForm (E40-S01)", () => {
  it("shows the setting and turns it off", async () => {
    vi.mocked(api.GET).mockResolvedValue({ data: { show: true } } as never);
    vi.mocked(api.PUT).mockResolvedValue({ data: { show: false } } as never);
    render(<QueryClientProvider client={new QueryClient()}><TypingSettingForm /></QueryClientProvider>);

    const toggle = await screen.findByRole("switch", { name: "Show when I'm typing" });
    await waitFor(() => expect(toggle.getAttribute("aria-checked")).toBe("true"));
    fireEvent.click(toggle);
    await waitFor(() => expect(api.PUT).toHaveBeenCalledWith("/api/me/typing", { body: { show: false } }));
    expect(screen.getByText(/Never while you're Invisible/)).toBeTruthy();
  });
});
