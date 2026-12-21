/** Lower ranks are shown first. Status leads; severity, priority, and risk break ties. */

type Signals = {
  has: boolean;
  status: number | null;
  risk: number | null;
};

const empty: Signals = { has: false, status: null, risk: null };

const statusRank: Record<string, number> = {
  ACTIVE: 0,
  OPEN: 0,
  AVAILABLE: 0,
  YES: 0,
  TRUE: 0,
  IN_PROGRESS: 1,
  PENDING: 2,
  ASSIGNED: 2,
  CHECKED_IN: 2,
  UNVERIFIED: 3,
  UNDER_VERIFICATION: 3,
  DETAILS_PENDING: 3,
  NEEDS_CORRECTION: 3,
  CONTAINED: 4,
  SUSPENDED: 4,
  ALLOCATED: 5,
  DISPATCHED: 5,
  VERIFIED: 6,
  RESOLVED: 7,
  COMPLETED: 7,
  CLOSED: 7,
  CHECKED_OUT: 7,
  TRANSFERRED: 7,
  DELIVERED: 7,
  CONFIRMED: 7,
  REJECTED: 7,
  CANCELLED: 7,
  DISMISSED: 7,
  FAILED: 7,
  DISABLED: 7,
  UNAVAILABLE: 7,
  NO: 7,
  FALSE: 7,
};

const riskRank: Record<string, number> = {
  CRITICAL: 0,
  HIGH: 1,
  INJURED: 2,
  MEDIUM: 3,
  LOW: 4,
  STABLE: 5,
  UNASSESSED: 6,
  NOT_ASSESSED: 6,
  UNSCORED: 6,
  DECEASED: 7,
};

const statusKeys = new Set([
  "status",
  "active",
  "available",
  "identity",
  "identitystatus",
  "compositionstatus",
]);
const riskKeys = new Set([
  "severity",
  "priority",
  "prioritylevel",
  "risk",
  "risklevel",
  "effectivelevel",
  "vulnerability",
  "vulnerabilitylevel",
  "condition",
]);

export type UrgencyField = { label: string; value: string };

export type UrgencyRow = {
  title: string;
  detail: string;
  columns?: UrgencyField[];
};

function codeOf(value: string): string {
  const text = value.trim();
  if (!text || text === "-" || text === "-") {
    return "";
  }
  return text.toUpperCase().replace(/[\s-]+/g, "_");
}

function fieldKey(label: string): string {
  return label.toLowerCase().replace(/[\s_]/g, "");
}

function tighten(status: number | null, rank: number | null): number | null {
  if (rank == null) {
    return status;
  }
  return status == null ? rank : Math.min(status, rank);
}

export function signalsFromFields(fields: readonly UrgencyField[]): Signals {
  let status: number | null = null;
  let risk: number | null = null;
  for (const field of fields) {
    const key = fieldKey(field.label);
    const code = codeOf(field.value);
    if (!code) {
      continue;
    }
    if (statusKeys.has(key)) {
      status = tighten(status, statusRank[code] ?? null);
    } else if (riskKeys.has(key)) {
      risk = tighten(risk, riskRank[code] ?? null);
    }
  }
  return { has: status != null || risk != null, status, risk };
}

function signalsFromText(text: string): Signals {
  const tokens = text.toUpperCase().split(/[^A-Z0-9]+/).filter(Boolean);
  const phrases = new Set(tokens);
  for (let index = 0; index < tokens.length - 1; index += 1) {
    phrases.add(`${tokens[index]}_${tokens[index + 1]}`);
  }
  let status: number | null = null;
  let risk: number | null = null;
  for (const token of phrases) {
    status = tighten(status, statusRank[token] ?? null);
    risk = tighten(risk, riskRank[token] ?? null);
  }
  return { has: status != null || risk != null, status, risk };
}

function signalsFromRow(row: UrgencyRow): Signals {
  if (row.columns && row.columns.length > 0) {
    return signalsFromFields(row.columns);
  }
  return signalsFromText(`${row.title} ${row.detail}`);
}

function signalsFromRecord(value: unknown): Signals {
  if (!value || typeof value !== "object" || Array.isArray(value)) {
    return empty;
  }
  const fields: UrgencyField[] = [];
  for (const [key, raw] of Object.entries(value as Record<string, unknown>)) {
    const normalized = fieldKey(key);
    if (!statusKeys.has(normalized) && !riskKeys.has(normalized)) {
      continue;
    }
    if (typeof raw === "boolean" && (normalized === "active" || normalized === "available")) {
      fields.push({ label: normalized === "available" ? "Status" : "Active", value: raw ? "Yes" : "No" });
    } else if (typeof raw === "string") {
      fields.push({ label: key, value: raw });
    }
  }
  return signalsFromFields(fields);
}

function compareSignals(left: Signals, right: Signals): number {
  if (!left.has && !right.has) {
    return 0;
  }
  if (!left.has) {
    return 1;
  }
  if (!right.has) {
    return -1;
  }
  if (left.status != null || right.status != null) {
    const diff = (left.status ?? 4) - (right.status ?? 4);
    if (diff !== 0) {
      return diff;
    }
  }
  if (left.risk != null || right.risk != null) {
    return (left.risk ?? 6) - (right.risk ?? 6);
  }
  return 0;
}

function isList<T>(value: readonly T[] | null | undefined): value is readonly T[] {
  return Array.isArray(value);
}

function bySignals<T>(items: readonly T[], signalsOf: (item: T) => Signals): T[] {
  // Callers must pass an array. A production HTML fallback is a string, and
  // strings do not implement Array.prototype.some.
  if (!Array.isArray(items)) {
    return [];
  }
  const ranked = items.some((item) => signalsOf(item).has);
  if (!ranked) {
    return items as T[];
  }
  return items
    .map((item, index) => ({ item, index, signals: signalsOf(item) }))
    .sort((left, right) => compareSignals(left.signals, right.signals) || left.index - right.index)
    .map((entry) => entry.item);
}

export function urgentFirst<T>(items: readonly T[] | null | undefined): T[] {
  if (!isList(items)) {
    return [];
  }
  return bySignals(items, signalsFromRecord);
}

export function orderRecordRows<T extends UrgencyRow>(rows: readonly T[] | null | undefined): T[] {
  if (!isList(rows)) {
    return [];
  }
  return bySignals(rows, signalsFromRow);
}

export function orderChoices<T extends { label: string; fields?: UrgencyField[] }>(options: readonly T[] | null | undefined): T[] {
  if (!isList(options)) {
    return [];
  }
  const rankedSlots: number[] = [];
  options.forEach((option, index) => {
    const signals = option.fields && option.fields.length > 0
      ? signalsFromFields(option.fields)
      : signalsFromText(option.label);
    if (signals.has) {
      rankedSlots.push(index);
    }
  });
  if (rankedSlots.length < 2) {
    return options as T[];
  }
  const ranked = bySignals(
    rankedSlots.map((index) => options[index]),
    (option) => (option.fields && option.fields.length > 0
      ? signalsFromFields(option.fields)
      : signalsFromText(option.label)),
  );
  const next = options.slice();
  rankedSlots.forEach((slot, index) => {
    next[slot] = ranked[index];
  });
  return next;
}

type PageLike<T> = { content?: T[]; totalElements: number };

function isPage<T>(value: unknown): value is PageLike<T> {
  // Boolean() is the original truthiness gate. It does not narrow null, and
  // typeof null is "object", so the null comparison is what lets TypeScript
  // accept `in`. That comparison runs only after Boolean(value) is true.
  return Boolean(value)
    && typeof value === "object"
    && value !== null
    && "totalElements" in value
    && Array.isArray((value as PageLike<T>).content);
}

export function sortPayload<T>(value: T): T {
  if (Array.isArray(value)) {
    return urgentFirst(value) as T;
  }
  if (isPage(value)) {
    return { ...value, content: urgentFirst(value.content ?? []) } as T;
  }
  return value;
}
