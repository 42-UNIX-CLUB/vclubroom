import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { cleanup, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { uploadMedia } from "@/features/media";
import { api } from "@/shared/api/client";
import { EmojiSettings } from "./EmojiSettings";
import { prepareEmoji } from "./prepare";

vi.mock("@/shared/api/client", () => ({ api: { GET: vi.fn(), POST: vi.fn(), DELETE: vi.fn() } }));
vi.mock("@/features/media", () => ({ uploadMedia: vi.fn() }));
vi.mock("./prepare", async (original) => ({ ...(await original<typeof import("./prepare")>()), prepareEmoji: vi.fn() }));
vi.mock("sonner", () => ({ toast: { success: vi.fn(), error: vi.fn() } }));

const parrot = { id: "e1", name: "party_parrot", url: "https://files.example/p.gif", posterUrl: "https://files.example/p.png", animated: true,
  addedBy: { id: "u-ana", login: "ana", displayName: "Ana" }, addedAt: "2026-12-03T10:00:00Z" };

function renderSet(canManage: boolean, emoji = [parrot]) {
  vi.mocked(api.GET).mockResolvedValue({ data: { emoji, canManage, max: 50 } } as never);
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  render(<QueryClientProvider client={client}><EmojiSettings clubId="club-1" /></QueryClientProvider>);
}

beforeEach(() => {
  vi.mocked(api.POST).mockResolvedValue({ data: { id: "e2" } } as never);
  vi.mocked(api.DELETE).mockResolvedValue({} as never);
});
afterEach(() => { cleanup(); vi.clearAllMocks(); });

describe("EmojiSettings (E39-S01)", () => {
  it("lists the club's emoji with the poster, and offers nothing to change without Manage emoji", async () => {
    renderSet(false);
    const list = await screen.findByRole("list", { name: "Emoji" });
    const img = within(list).getByRole("img", { name: ":party_parrot:" });
    expect(img.getAttribute("src")).toBe("https://files.example/p.png");                      // still in settings
    fireEvent.mouseEnter(img);
    expect(img.getAttribute("src")).toBe("https://files.example/p.gif");                      // plays on hover
    expect(screen.queryByRole("button", { name: "Remove :party_parrot:" })).toBeNull();
    expect(screen.queryByRole("button", { name: "Add emoji" })).toBeNull();
  });

  it("adds an animated emoji with its poster, and removes one after a confirmation", async () => {
    renderSet(true, [parrot]);
    expect(await screen.findByText(/^Added by Ana · /)).toBeTruthy();
    vi.mocked(prepareEmoji).mockResolvedValue({ file: new File(["a"], "cat.gif", { type: "image/gif" }),
      poster: new File(["p"], "cat-poster.png", { type: "image/png" }), animated: true, previewUrl: "blob:x" });
    vi.mocked(uploadMedia).mockResolvedValueOnce("m-anim").mockResolvedValueOnce("m-poster");
    const file = await screen.findByLabelText("Emoji image");
    fireEvent.change(file, { target: { files: [new File(["a"], "Dancing Cat.gif", { type: "image/gif" })] } });
    await waitFor(() => expect((screen.getByRole("textbox", { name: "Name" }) as HTMLInputElement).value).toBe("dancing_cat"));
    fireEvent.click(screen.getByRole("button", { name: "Add emoji" }));
    await waitFor(() => expect(api.POST).toHaveBeenCalledWith("/api/clubs/{clubId}/emoji",
      { params: { path: { clubId: "club-1" } }, body: { name: "dancing_cat", mediaId: "m-anim", posterId: "m-poster", animated: true } }));

    fireEvent.click(screen.getByRole("button", { name: "Remove :party_parrot:" }));
    fireEvent.click(await screen.findByRole("button", { name: "Remove" }));
    await waitFor(() => expect(api.DELETE).toHaveBeenCalledWith("/api/emoji/{emojiId}", { params: { path: { emojiId: "e1" } } }));
  });

  it("says what's wrong with a file", async () => {
    renderSet(true, []);
    vi.mocked(prepareEmoji).mockRejectedValue(new Error("Animated emoji can be up to 512 by 512 pixels."));
    fireEvent.change(await screen.findByLabelText("Emoji image"), { target: { files: [new File(["a"], "big.gif", { type: "image/gif" })] } });
    expect((await screen.findByRole("alert")).textContent).toBe("Animated emoji can be up to 512 by 512 pixels.");
    expect(screen.getByRole("button", { name: "Add emoji" }).hasAttribute("disabled")).toBe(true);
  });
});
