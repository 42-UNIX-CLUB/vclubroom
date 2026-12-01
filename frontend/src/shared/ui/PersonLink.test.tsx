import { cleanup, render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { afterEach, describe, expect, it } from "vitest";
import { PersonLink } from "./PersonLink";

afterEach(cleanup);

describe("PersonLink", () => {
  it("links a name to the profile, named for screen readers", () => {
    render(<MemoryRouter><PersonLink login="ada" name="Ada Lopes" /></MemoryRouter>);
    const link = screen.getByRole("link", { name: "Profile of Ada Lopes" });
    expect(link.getAttribute("href")).toBe("/u/ada");
    expect(link.textContent).toBe("Ada Lopes");
  });

  it("is plain text without a login", () => {
    render(<MemoryRouter><PersonLink name="Unknown user" /></MemoryRouter>);
    expect(screen.queryByRole("link")).toBeNull();
    expect(screen.getByText("Unknown user")).toBeTruthy();
  });
});
