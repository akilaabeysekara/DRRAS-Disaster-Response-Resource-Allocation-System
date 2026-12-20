import { readSession } from "./session";
import { sortPayload } from "./urgency";

export class ApiError extends Error {
  status: number;

  constructor(message: string, status: number) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

export type ApiFailure = {
  message?: string;
  data?: unknown;
};

let onUnauthorized: (() => void) | null = null;

export function setUnauthorizedHandler(handler: (() => void) | null): void {
  onUnauthorized = handler;
}

export function apiBaseUrl(): string {
  return import.meta.env.VITE_API_BASE_URL ?? "";
}

export function errorMessage(payload: unknown, fallback: string): string {
  if (!payload || typeof payload !== "object") {
    return fallback;
  }
  const body = payload as ApiFailure;
  const message = body.message?.trim() ?? "";
  if (typeof body.data === "string" && body.data.trim()) {
    return body.data.trim();
  }
  if (body.data && typeof body.data === "object") {
    const details = Object.values(body.data as Record<string, unknown>)
      .map((value) => String(value))
      .filter((value) => value && value !== "null");
    if (details.length > 0) {
      return message ? `${message}: ${details.join(", ")}` : details.join(", ");
    }
  }
  return message || fallback;
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers);
  headers.set("Accept", "application/json");
  if (options.body) {
    headers.set("Content-Type", "application/json");
  }
  const token = readSession()?.token;
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }
  // Free ngrok URLs otherwise return an HTML warning page to browser requests.
  if (apiBaseUrl().includes("ngrok")) {
    headers.set("ngrok-skip-browser-warning", "true");
  }

  let response: Response;
  try {
    response = await fetch(`${apiBaseUrl()}${path}`, { ...options, headers });
  } catch {
    throw new Error("The DRRAS API is not reachable.");
  }

  const text = await response.text();
  let payload: unknown = null;
  if (text) {
    try {
      payload = JSON.parse(text);
    } catch {
      if (response.ok) {
        return text as T;
      }
      throw new Error(response.statusText || "Request failed");
    }
  }
  if (!response.ok) {
    if (response.status === 401 && token) {
      onUnauthorized?.();
    }
    const fallback = response.status === 403
      ? "You do not have access to that operation."
      : response.status === 401
        ? "Sign in is required."
        : response.statusText || "Request failed";
    throw new ApiError(errorMessage(payload, fallback), response.status);
  }
  if (payload && typeof payload === "object" && "data" in payload) {
    return sortPayload((payload as { data: T }).data);
  }
  return sortPayload(payload as T);
}

export type AssistantReply = {
  text: string;
  operational?: string;
};

const RECORDED_EMPTY = "Recorded decision-support data is not available. No record was changed.";
const NARRATED_EMPTY = "A narrated explanation is not available. No DRRAS record was changed.";

export function operationalText(payload: { answer?: string; dataUsed?: string[] } | null | undefined): string | undefined {
  const used = payload?.dataUsed ?? [];
  if (!used.includes("priorities") && !used.includes("shortages")) {
    return undefined;
  }
  const text = payload?.answer?.trim();
  return text || undefined;
}

async function operationalAnswer(message: string): Promise<string | undefined> {
  if (!readSession()?.token) {
    return undefined;
  }
  try {
    const data = await api<{ answer?: string; dataUsed?: string[] }>("/api/v1/decision-support/assist", {
      method: "POST",
      body: JSON.stringify({ message }),
    });
    return operationalText(data);
  } catch {
    return undefined;
  }
}

export async function askAssistant(message: string): Promise<AssistantReply> {
  const [data, operational] = await Promise.all([
    api<{ response?: string }>("/api/v1/chat/message", {
      method: "POST",
      body: JSON.stringify({ message }),
    }),
    operationalAnswer(message),
  ]);
  return {
    text: data.response?.trim() || RECORDED_EMPTY,
    operational,
  };
}

export async function askNarratedAssistant(message: string): Promise<AssistantReply> {
  const [data, operational] = await Promise.all([
    api<{ message?: string }>("/api/v1/ai/chat", {
      method: "POST",
      body: JSON.stringify({ message }),
    }),
    operationalAnswer(message),
  ]);
  return {
    text: data.message?.trim() || NARRATED_EMPTY,
    operational,
  };
}
