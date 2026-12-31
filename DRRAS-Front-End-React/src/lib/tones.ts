/** Shared visual meaning for priority, severity, condition, and status values. */

export type ToneName =
  | "critical"
  | "high"
  | "medium"
  | "low"
  | "pending"
  | "assigned"
  | "progress"
  | "complete"
  | "active"
  | "inactive"
  | "danger"
  | "neutral";

const aliases: Record<string, string> = {
  NOT_ASSESSED: "UNASSESSED",
  UNSCORED: "UNASSESSED",
  TRUE: "YES",
  FALSE: "NO",
};

const priorityTone: Record<string, ToneName> = {
  CRITICAL: "critical",
  HIGH: "high",
  MEDIUM: "medium",
  LOW: "low",
  UNASSESSED: "neutral",
};

const conditionTone: Record<string, ToneName> = {
  CRITICAL: "critical",
  INJURED: "high",
  STABLE: "low",
  DECEASED: "inactive",
};

const statusTone: Record<string, ToneName> = {
  PENDING: "pending",
  DETAILS_PENDING: "pending",
  UNVERIFIED: "pending",
  UNDER_VERIFICATION: "pending",
  NEEDS_CORRECTION: "high",
  ASSIGNED: "assigned",
  ALLOCATED: "assigned",
  DISPATCHED: "progress",
  IN_PROGRESS: "progress",
  CHECKED_IN: "progress",
  ACTIVE: "active",
  OPEN: "active",
  AVAILABLE: "active",
  YES: "active",
  CONTAINED: "medium",
  SUSPENDED: "medium",
  COMPLETED: "complete",
  RESOLVED: "complete",
  CHECKED_OUT: "complete",
  TRANSFERRED: "complete",
  DELIVERED: "complete",
  CONFIRMED: "complete",
  VERIFIED: "complete",
  RECORDED: "complete",
  REJECTED: "danger",
  FAILED: "danger",
  DISMISSED: "danger",
  CANCELLED: "inactive",
  CLOSED: "inactive",
  DISABLED: "inactive",
  UNAVAILABLE: "inactive",
  NO: "inactive",
  INACTIVE: "inactive",
};

const priorityKeys = new Set([
  "priority",
  "prioritylevel",
  "severity",
  "risk",
  "risklevel",
  "effectivelevel",
  "vulnerability",
  "vulnerabilitylevel",
]);

const conditionKeys = new Set(["condition"]);

const statusKeys = new Set([
  "status",
  "active",
  "available",
  "identity",
  "identitystatus",
  "compositionstatus",
]);

export function toneCode(value: string): string {
  const text = value.trim();
  if (!text || text === "-") {
    return "";
  }
  const code = text.toUpperCase().replace(/[\s-]+/g, "_");
  return aliases[code] ?? code;
}

function fieldKey(label: string | undefined): string {
  return (label ?? "").toLowerCase().replace(/[\s_]+/g, "");
}

export function toneFor(value: string, column?: string): ToneName | null {
  const code = toneCode(value);
  if (!code) {
    return null;
  }
  const key = fieldKey(column);
  if (priorityKeys.has(key)) {
    return priorityTone[code] ?? conditionTone[code] ?? null;
  }
  if (conditionKeys.has(key)) {
    return conditionTone[code] ?? priorityTone[code] ?? null;
  }
  if (statusKeys.has(key)) {
    return statusTone[code] ?? null;
  }
  return priorityTone[code] ?? conditionTone[code] ?? statusTone[code] ?? null;
}

export function badgeClass(tone: ToneName): string {
  return `drras-badge drras-badge-${tone}`;
}

export function toneClass(value: string, column?: string): string | null {
  const tone = toneFor(value, column);
  return tone ? badgeClass(tone) : null;
}
