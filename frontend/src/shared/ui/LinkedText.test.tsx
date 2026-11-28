import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, describe, expect, it } from "vitest";
import { LinkedText } from "./LinkedText";

afterEach(cleanup);

describe("LinkedText", () => {
  it("makes http(s) links clickable, leaving punctuation and the rest as text", () => {
    const { container } = render(<p><LinkedText>{"Rules at https://example.com/rules. And (http://a.test/x)!"}</LinkedText></p>);

    const links = screen.getAllByRole("link");
    expect(links.map((link) => link.getAttribute("href"))).toEqual(["https://example.com/rules", "http://a.test/x"]);
    expect(links[0].getAttribute("rel")).toBe("noopener noreferrer nofollow");
    expect(container.textContent).toBe("Rules at https://example.com/rules. And (http://a.test/x)!");
  });

  it("never turns other schemes or markup into elements", () => {
    const { container } = render(<p><LinkedText>{"javascript:alert(1) <b>hi</b> **bold**"}</LinkedText></p>);

    expect(container.querySelector("a, b, strong")).toBeNull();
    expect(container.textContent).toBe("javascript:alert(1) <b>hi</b> **bold**");
  });
});
