const UUID_PATTERN =
  /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

const UUID_IN_TEXT =
  /[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/gi;

export function isUuid(value: string | null | undefined): boolean {
  return Boolean(value && UUID_PATTERN.test(value.trim()));
}

export function formatUuid(value: string | null | undefined): string {
  if (value == null) {
    return "-";
  }
  const text = value.trim();
  if (!text) {
    return "-";
  }
  if (!isUuid(text)) {
    return text;
  }
  return `...${text.slice(-8)}`;
}

export function uuidsIn(value: string): string[] {
  return value.match(UUID_IN_TEXT) ?? [];
}

export function isLongTechnicalId(value: string): boolean {
  const text = value.trim();
  return text.length >= 20 && !/\s/.test(text) && /[0-9]/.test(text);
}
