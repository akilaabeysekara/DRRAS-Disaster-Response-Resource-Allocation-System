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
  return (import.meta.env.VITE_API_BASE_URL ?? "").trim().replace(/\/+$/, "");
}

export function apiRequestUrl(path: string): string {
  const base = apiBaseUrl();
  // Production builds have no Vite proxy. An empty base would send /api to the
  // static host, which returns the SPA HTML for GET and 405 for POST.
  if (!base && import.meta.env.PROD) {
    throw new Error("The DRRAS API URL is not configured.");
  }
  return `${base}${path}`;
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
    response = await fetch(apiRequestUrl(path), { ...options, headers });
  } catch (reason: unknown) {
    if (reason instanceof Error && reason.message === "The DRRAS API URL is not configured.") {
      throw reason;
    }
    throw new Error("The DRRAS API is not reachable.");
  }

  const text = await response.text();
  let payload: unknown = null;
  if (text) {
    try {
      payload = JSON.parse(text);
    } catch {
      if (!response.ok) {
        throw new ApiError(response.statusText || "Request failed", response.status);
      }
      throw new Error("The DRRAS API returned an unexpected response.");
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
  narrationUnavailable?: boolean;
};

export const RECORDED_MODE_ADVICE =
  "Narrated mode is not available. Switch to Recorded mode to read verified DRRAS records.";

export function withRecordedModeAdvice(text: string): string {
  const trimmed = text.trim();
  if (!trimmed) {
    return RECORDED_MODE_ADVICE;
  }
  if (trimmed.includes("Switch to Recorded mode")) {
    return trimmed;
  }
  return `${trimmed}\n\n${RECORDED_MODE_ADVICE}`;
}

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

export function conversationalAssistantMessage(message: string): boolean {
  const lower = message.trim().replace(/\s+/g, " ").toLowerCase();
  if (!lower) {
    return true;
  }
  if (/^(hi|hello|hey|thanks|thank you|good (morning|afternoon|evening))\b[.! ]*$/.test(lower)) {
    return true;
  }
  if (/^(thanks|thank you|thankyou)( so much| a lot| very much)?[.! ]*$/.test(lower)) {
    return true;
  }
  return /^(help|help me|please help|can you help|could you help|i need help|i need some help|need help|assistance|i need assistance)[.!? ]*$/.test(lower);
}

async function operationalAnswer(message: string): Promise<string | undefined> {
  if (!readSession()?.token || conversationalAssistantMessage(message)) {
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
    api<{ message?: string; narrated?: boolean; narrationUnavailable?: boolean }>("/api/v1/ai/chat", {
      method: "POST",
      body: JSON.stringify({ message }),
    }),
    operationalAnswer(message),
  ]);
  const text = data.message?.trim() || NARRATED_EMPTY;
  const narrationUnavailable = data.narrationUnavailable === true
    || text === NARRATED_EMPTY
    || text.includes("narrated explanation is not available");
  return {
    text: narrationUnavailable ? withRecordedModeAdvice(text) : text,
    operational,
    narrationUnavailable,
  };
}
