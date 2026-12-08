import type { Role } from "./session";

export type NavAccess = "anyone" | "signedIn" | "staff" | "admin";

export type NavItem = {
  name: string;
  path: string;
  access: NavAccess;
  staffFooter?: boolean;
};

export const navigation: NavItem[] = [
  { name: "Dashboard", path: "/dashboard", access: "anyone" },
  { name: "Requests", path: "/victim-requests", access: "anyone" },
  { name: "Situation", path: "/operations", access: "anyone" },
  { name: "Alerts", path: "/alerts", access: "anyone" },
  { name: "Map", path: "/map", access: "anyone" },
  { name: "Weather", path: "/weather", access: "anyone", staffFooter: true },
  { name: "Damage", path: "/damage", access: "anyone", staffFooter: true },
  { name: "Donations", path: "/donations", access: "anyone", staffFooter: true },
  { name: "Resources", path: "/resources", access: "staff", staffFooter: true },
  { name: "Aid", path: "/aid", access: "staff", staffFooter: true },
  { name: "Decisions", path: "/decision-support", access: "staff", staffFooter: true },
  { name: "Reports", path: "/reports", access: "staff", staffFooter: true },
  { name: "Accounts", path: "/users", access: "admin" },
];

export function isStaff(role: Role | null | undefined): boolean {
  return role === "ADMIN" || role === "OFFICER";
}

export function isAdmin(role: Role | null | undefined): boolean {
  return role === "ADMIN";
}

export function roleName(role: Role | null | undefined): "Admin" | "Officer" | "Public" | null {
  if (role === "ADMIN") {
    return "Admin";
  }
  if (role === "OFFICER") {
    return "Officer";
  }
  if (role === "PUBLIC") {
    return "Public";
  }
  return null;
}

export function canSee(access: NavAccess, role: Role | null | undefined): boolean {
  if (access === "anyone") {
    return true;
  }
  if (!role) {
    return false;
  }
  if (access === "signedIn") {
    return true;
  }
  if (access === "staff") {
    return isStaff(role);
  }
  return role === "ADMIN";
}
