export function hashTargetId(hash: string): string {
  const raw = hash.replace(/^#/, "").trim();
  if (!raw) {
    return "";
  }
  try {
    return decodeURIComponent(raw);
  } catch {
    return raw;
  }
}

export function scrollPage(hash: string): void {
  const id = hashTargetId(hash);
  if (id) {
    const target = document.getElementById(id);
    if (target) {
      target.scrollIntoView({ block: "start" });
      return;
    }
  }
  window.scrollTo(0, 0);
}
