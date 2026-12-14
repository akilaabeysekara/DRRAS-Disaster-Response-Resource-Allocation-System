import { describe, expect, it } from "vitest";
import { PASSWORD_RESET_ACCEPTED, resetPasswordError, resetTokenFromSearch } from "../src/lib/passwordReset";
import { PASSWORD_POLICY } from "../src/lib/passwordPolicy";

describe("password reset", () => {
  it("reads a reset token from the email link", () => {
    expect(resetTokenFromSearch("?token=abc_def-123")).toBe("abc_def-123");
    expect(resetTokenFromSearch("")).toBe("");
    expect(resetTokenFromSearch("?token=%20")).toBe("");
  });

  it("checks the password policy and confirmation before calling the API", () => {
    expect(resetPasswordError("short", "short")).toBe(PASSWORD_POLICY);
    expect(resetPasswordError("shelter-map-19", "shelter-map-20")).toBe("Passwords do not match.");
    expect(resetPasswordError("shelter-map-19", "shelter-map-19")).toBe("");
  });

  it("uses the same public acceptance text for every address", () => {
    expect(PASSWORD_RESET_ACCEPTED).toContain("If an account exists");
    expect(PASSWORD_RESET_ACCEPTED.toLowerCase()).not.toContain("not registered");
  });
});
