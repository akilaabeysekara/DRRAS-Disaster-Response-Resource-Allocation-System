import { PASSWORD_POLICY, passwordAccepted } from "./passwordPolicy";

export const PASSWORD_RESET_ACCEPTED =
  "If an account exists for that email, a password reset link has been sent.";

export function forgotPasswordError(email: string): string {
  const address = email.trim();
  if (!address) {
    return "Enter the email address on your account.";
  }
  if (address.length > 100 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(address)) {
    return "Enter a valid email address.";
  }
  return "";
}

export function resetTokenFromSearch(search: string): string {
  const query = search.startsWith("?") ? search.slice(1) : search;
  return new URLSearchParams(query).get("token")?.trim() ?? "";
}

export function resetPasswordError(password: string, confirm: string): string {
  if (!passwordAccepted(password)) {
    return PASSWORD_POLICY;
  }
  if (password !== confirm) {
    return "Passwords do not match.";
  }
  return "";
}
