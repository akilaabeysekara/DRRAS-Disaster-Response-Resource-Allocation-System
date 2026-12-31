import { describe, expect, it } from "vitest";
import { toneFor } from "../src/lib/tones";

describe("tones", () => {
  it("maps the same priority to the same tone in every module", () => {
    expect(toneFor("CRITICAL", "Priority")).toBe("critical");
    expect(toneFor("High", "Severity")).toBe("high");
    expect(toneFor("MEDIUM", "Risk")).toBe("medium");
    expect(toneFor("low", "Vulnerability")).toBe("low");
    expect(toneFor("Not assessed", "Risk")).toBe("neutral");
    expect(toneFor("Unscored", "Priority")).toBe("neutral");
  });

  it("maps statuses that share a meaning to compatible tones", () => {
    expect(toneFor("Pending", "Status")).toBe("pending");
    expect(toneFor("UNVERIFIED", "Status")).toBe("pending");
    expect(toneFor("Assigned", "Status")).toBe("assigned");
    expect(toneFor("IN_PROGRESS", "Status")).toBe("progress");
    expect(toneFor("Active", "Status")).toBe("active");
    expect(toneFor("Completed", "Status")).toBe("complete");
    expect(toneFor("RESOLVED", "Status")).toBe("complete");
    expect(toneFor("Rejected", "Status")).toBe("danger");
    expect(toneFor("FAILED", "Status")).toBe("danger");
    expect(toneFor("Cancelled", "Status")).toBe("inactive");
    expect(toneFor("Yes", "Active")).toBe("active");
    expect(toneFor("No", "Active")).toBe("inactive");
    expect(toneFor("disabled", "Status")).toBe("inactive");
    expect(toneFor("recorded", "Status")).toBe("complete");
  });

  it("maps victim condition with the same critical and high meaning", () => {
    expect(toneFor("CRITICAL", "Condition")).toBe("critical");
    expect(toneFor("Injured", "Condition")).toBe("high");
    expect(toneFor("Stable", "Condition")).toBe("low");
  });
});
