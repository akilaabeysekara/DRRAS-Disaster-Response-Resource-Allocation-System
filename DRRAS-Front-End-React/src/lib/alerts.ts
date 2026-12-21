import { useEffect, useRef } from "react";

export type AlertKind = "error" | "success";

export type AlertItem = {
  id: number;
  kind: AlertKind;
  text: string;
};

export const ALERT_DURATION_MS = 2000;

const listeners = new Set<(item: AlertItem) => void>();
let nextId = 1;

export function announce(kind: AlertKind, text: string) {
  const trimmed = text.trim();
  if (!trimmed) {
    return;
  }
  const item = { id: nextId, kind, text: trimmed };
  nextId += 1;
  listeners.forEach((listener) => listener(item));
}

export function subscribeAlerts(listener: (item: AlertItem) => void) {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

/** Shows the same outcome in the page text and as an alert. Skips a repeat of the current text. */
export function useAnnounce(error = "", message = "") {
  const seen = useRef({ error: "", message: "" });
  useEffect(() => {
    if (error && error !== seen.current.error) {
      announce("error", error);
    }
    if (message && message !== seen.current.message) {
      announce("success", message);
    }
    seen.current = { error, message };
  }, [error, message]);
}
