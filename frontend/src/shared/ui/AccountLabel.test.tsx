import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { AccountLabel } from "./AccountLabel";

describe("AccountLabel (U-16)", () => {
  it("names the label, and shows nothing for students", () => {
    const { container, rerender } = render(<AccountLabel label="PARTNER" />);
    expect(screen.getByText("Partner")).toBeTruthy();
    rerender(<AccountLabel label={undefined} />);
    expect(container.textContent).toBe("");
  });
});
