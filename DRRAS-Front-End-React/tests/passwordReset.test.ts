import { describe, expect, it } from "vitest";
import { forgotPasswordError, PASSWORD_RESET_ACCEPTED, resetPasswordError, resetTokenFromSearch } from "../src/lib/passwordReset";
import { PASSWORD_POLICY } from "../src/lib/passwordPolicy";

describe("password reset", () => {
  it("reads a reset token from the email link", () => {
    expect(resetTokenFromSearch("?token=abc_def-123")).toBe("abc_def-123");
    expect(resetTokenFromSearch("?token=abc_def-123&utm_source=mail")).toBe("abc_def-123");
    expect(resetTokenFromSearch("token=abc_def-123")).toBe("abc_def-123");
    expect(resetTokenFromSearch("")).toBe("");
    expect(resetTokenFromSearch("?token=%20")).toBe("");
  });

  it("checks the password policy and confirmation before calling the API", () => {
    expect(resetPasswordError("short", "short")).toBe(PASSWORD_POLICY);
    expect(resetPasswordError("shelter-map-19", "shelter-map-20")).toBe("Passwords do not match.");
    expect(resetPasswordError("shelter-map-19", "shelter-map-19")).toBe("");
  });

  it("checks the email address before requesting a reset link", () => {
    expect(forgotPasswordError("")).toBe("Enter the email address on your account.");
    expect(forgotPasswordError("  ")).toBe("Enter the email address on your account.");
    expect(forgotPasswordError("not-an-email")).toBe("Enter a valid email address.");
    expect(forgotPasswordError("ada@drras.dev")).toBe("");
  });

  it("uses the acceptance text after a registered account is accepted", () => {
    expect(PASSWORD_RESET_ACCEPTED).toBe("If an account exists for that email, a password reset link has been sent.");
  });
});
