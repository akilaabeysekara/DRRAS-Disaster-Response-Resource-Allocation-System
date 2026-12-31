import { describe, expect, it } from "vitest";
import { formatUuid, isLongTechnicalId, isUuid, uuidsIn } from "../src/lib/identifiers";

describe("identifiers", () => {
  it("shortens a UUID to the last 8 characters", () => {
    expect(formatUuid("b22ce008-0001-40c0-8000-000000001234")).toBe("...00001234");
  });

  it("leaves non-UUID values unchanged", () => {
    expect(formatUuid("Pending")).toBe("Pending");
    expect(formatUuid("")).toBe("-");
    expect(formatUuid(null)).toBe("-");
    expect(formatUuid(undefined)).toBe("-");
  });

  it("detects UUID and long technical values", () => {
    expect(isUuid("0f113fa7-a387-4e1d-b3e4-91ad1ec2d4b5")).toBe(true);
    expect(isUuid("Kamal")).toBe(false);
    expect(isLongTechnicalId("DRRAS5ef8768be0634a43b7b1b8224cf1ee04")).toBe(true);
    expect(uuidsIn("Donation 0f113fa7-a387-4e1d-b3e4-91ad1ec2d4b5")).toEqual([
      "0f113fa7-a387-4e1d-b3e4-91ad1ec2d4b5",
    ]);
  });
});
