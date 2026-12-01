import type { Role } from "./session";

export function isStaff(role: Role | null | undefined): boolean {
  return role === "ADMIN" || role === "OFFICER";
}
