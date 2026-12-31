import { describe, expect, it } from "vitest";
import { hashTargetId } from "../src/lib/scrollPage";

describe("hashTargetId", () => {
  it("reads a subsection id from a hash", () => {
    expect(hashTargetId("#emergency-guide")).toBe("emergency-guide");
    expect(hashTargetId("#register")).toBe("register");
  });

  it("returns an empty id when the page has no subsection hash", () => {
    expect(hashTargetId("")).toBe("");
    expect(hashTargetId("#")).toBe("");
  });
});
