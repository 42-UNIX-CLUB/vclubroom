import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, describe, expect, it } from "vitest";
import { Markdown } from "./Markdown";

afterEach(cleanup);

describe("Markdown", () => {
  it("renders formatting and opens links safely in a new tab", () => {
    render(<Markdown>{"**Blitz** night, details on [our site](https://example.com)."}</Markdown>);

    expect(screen.getByText("Blitz").tagName).toBe("STRONG");
    const link = screen.getByRole("link", { name: "our site" });
    expect(link.getAttribute("href")).toBe("https://example.com");
    expect(link.getAttribute("target")).toBe("_blank");
    expect(link.getAttribute("rel")).toBe("noopener noreferrer nofollow");
  });

  it("never renders raw HTML or javascript: links", () => {
    const { container } = render(
      <Markdown>{'<script>alert(1)</script> <img src=x onerror="alert(1)"> [click](javascript:alert(1))'}</Markdown>,
    );

    expect(container.querySelector("script, img")).toBeNull();
    expect(container.querySelector("a")?.getAttribute("href") ?? "").not.toContain("javascript");
  });

  it("links bare URLs and renders tables, task lists and strikethrough", () => {
    const { container } = render(
      <Markdown>{"See https://example.com/rules\n\n| Day | Game |\n|---|---|\n| Mon | Blitz |\n\n- [x] book the room\n- [ ] bring boards\n\n~~Tuesday~~"}</Markdown>,
    );

    expect(screen.getByRole("link", { name: "https://example.com/rules" }).getAttribute("target")).toBe("_blank");
    expect(screen.getByRole("columnheader", { name: "Game" })).toBeTruthy();
    expect(screen.getByRole("cell", { name: "Blitz" })).toBeTruthy();
    const boxes = container.querySelectorAll<HTMLInputElement>("input[type=checkbox]");
    expect([...boxes].map((box) => [box.checked, box.disabled])).toEqual([[true, true], [false, true]]);
    expect(screen.getByText("Tuesday").tagName).toBe("DEL");
  });

  it("shows this site's images sized to fit, and others only as a link", () => {
    render(<Markdown>{"![Board](/media/board.png) ![Tracker](https://tracker.example/pixel.gif)"}</Markdown>);

    const image = screen.getByRole("img", { name: "Board" });
    expect(image.getAttribute("src")).toBe("/media/board.png");
    expect(image.className).toContain("max-w-full");
    expect(screen.queryByRole("img", { name: "Tracker" })).toBeNull();
    expect(screen.getByRole("link", { name: "Tracker" }).getAttribute("href")).toBe("https://tracker.example/pixel.gif");
  });
});
