import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { MODE_COPY } from "../src/components/chatbot/ChatBot";
import { askAssistant, askNarratedAssistant, conversationalAssistantMessage, operationalText, RECORDED_MODE_ADVICE, withRecordedModeAdvice } from "../src/lib/api";

const storage = new Map<string, string>();

function installStorage(): void {
  vi.stubGlobal("sessionStorage", {
    getItem: (key: string) => storage.get(key) ?? null,
    setItem: (key: string, value: string) => { storage.set(key, value); },
    removeItem: (key: string) => { storage.delete(key); },
    clear: () => { storage.clear(); },
  });
}

beforeEach(() => {
  storage.clear();
  installStorage();
});

function json(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}

afterEach(() => {
  storage.clear();
  vi.unstubAllGlobals();
});

describe("assistant access", () => {
  it("lets a guest ask for recorded public information", async () => {
    const fetchMock = vi.fn(async (url: string, init?: RequestInit) => {
      expect(String(url)).toContain("/api/v1/chat/message");
      expect(new Headers(init?.headers).get("Authorization")).toBeNull();
      return json({ response: "DISASTER RISK SUMMARY\nColombo - Kelani flood plain." });
    });
    vi.stubGlobal("fetch", fetchMock);

    const reply = await askAssistant("Which areas have critical disaster risks?");

    expect(reply.text).toContain("Kelani flood plain");
    expect(reply.operational).toBeUndefined();
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });

  it("asks the narrated endpoint for a different explanation", async () => {
    vi.stubGlobal("fetch", vi.fn(async (url: string) => {
      expect(String(url)).toContain("/api/v1/ai/chat");
      return json({ message: "The recorded Colombo area needs official warnings." });
    }));

    const reply = await askNarratedAssistant("Explain the situation in Colombo");

    expect(reply.text).not.toContain("DISASTER RISK SUMMARY");
    expect(reply.text).toContain("official warnings");
    expect(reply.narrationUnavailable).toBe(false);
  });

  it("advises Recorded mode when narrated replies are unavailable", async () => {
    vi.stubGlobal("fetch", vi.fn(async (url: string) => {
      expect(String(url)).toContain("/api/v1/ai/chat");
      return json({
        message: "A narrated explanation is not available. No DRRAS record was changed.",
        narrated: false,
        narrationUnavailable: true,
      });
    }));

    const reply = await askNarratedAssistant("Explain the situation in Colombo");

    expect(reply.narrationUnavailable).toBe(true);
    expect(reply.text).toContain("narrated explanation is not available");
    expect(reply.text).toContain(RECORDED_MODE_ADVICE);
    expect(withRecordedModeAdvice("The DRRAS API is not reachable.")).toContain("Switch to Recorded mode");
  });

  it("shows operational text only when the backend returns staff sources", async () => {
    storage.set("drras.session", JSON.stringify({
      token: "officer-token",
      role: "PUBLIC",
      username: "officer",
      email: "officer@drras.test",
    }));
    vi.stubGlobal("fetch", vi.fn(async (url: string, init?: RequestInit) => {
      const path = String(url);
      expect(new Headers(init?.headers).get("Authorization")).toBe("Bearer officer-token");
      if (path.includes("/api/v1/chat/message")) {
        return json({ response: "Public summary" });
      }
      if (path.includes("/api/v1/decision-support/assist")) {
        return json({
          status: 200,
          message: "Advisory decision support",
          data: {
            answer: "Open request order and shortage hints.",
            dataUsed: ["risks", "priorities", "shortages"],
          },
        });
      }
      throw new Error(path);
    }));

    const reply = await askAssistant("What needs attention?");

    expect(reply.text).toBe("Public summary");
    expect(reply.operational).toBe("Open request order and shortage hints.");
  });

  it("ignores the stored role when the backend omits operational sources", async () => {
    storage.set("drras.session", JSON.stringify({
      token: "donor-token",
      role: "OFFICER",
      username: "donor",
      email: "donor@drras.test",
    }));
    vi.stubGlobal("fetch", vi.fn(async (url: string) => {
      if (String(url).includes("/api/v1/ai/chat")) {
        return json({ message: "Public explanation" });
      }
      return json({
        data: { answer: "Same public districts.", dataUsed: ["risks"] },
      });
    }));

    const reply = await askNarratedAssistant("What is happening in Kandy?");

    expect(reply.text).toBe("Public explanation");
    expect(reply.operational).toBeUndefined();
  });

  it("does not treat a public payload as operational", () => {
    expect(operationalText({ answer: "Colombo is CRITICAL", dataUsed: ["risks"] })).toBeUndefined();
    expect(operationalText({ answer: "Requests", dataUsed: ["priorities"] })).toBe("Requests");
  });

  it("does not request operational support for a greeting", async () => {
    storage.set("drras.session", JSON.stringify({
      token: "officer-token",
      role: "OFFICER",
      username: "officer",
      email: "officer@drras.test",
    }));
    const fetchMock = vi.fn(async (url: string) => {
      expect(String(url)).toContain("/api/v1/chat/message");
      return json({ response: "Hello! Welcome to DRRAS." });
    });
    vi.stubGlobal("fetch", fetchMock);

    const reply = await askAssistant("Hi");

    expect(conversationalAssistantMessage("Hi")).toBe(true);
    expect(reply.text).toBe("Hello! Welcome to DRRAS.");
    expect(reply.operational).toBeUndefined();
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });

  it("keeps a general narrated reply free of operational support", async () => {
    storage.set("drras.session", JSON.stringify({
      token: "officer-token",
      role: "OFFICER",
      username: "officer",
      email: "officer@drras.test",
    }));
    vi.stubGlobal("fetch", vi.fn(async (url: string) => {
      if (String(url).includes("/api/v1/ai/chat")) {
        return json({ message: "I can help with recorded disaster risks, districts, shelters, and safety precautions." });
      }
      return json({
        data: {
          answer: "I can help with recorded disaster risks, districts, shelters, and safety precautions.",
          dataUsed: [],
        },
      });
    }));

    const reply = await askNarratedAssistant("What is DRRAS?");

    expect(reply.text).toContain("recorded disaster risks");
    expect(reply.text).not.toContain("Recorded risk areas");
    expect(reply.operational).toBeUndefined();
  });
});

describe("assistant modes", () => {
  it("uses different labels for recorded and narrated replies", () => {
    expect(MODE_COPY.recorded.description).toBe("Verified information from DRRAS records.");
    expect(MODE_COPY.narrated.description).toBe(
      "AI-generated explanations and recommendations based on DRRAS information.",
    );
    expect(MODE_COPY.recorded.description).not.toBe(MODE_COPY.narrated.description);
    expect(MODE_COPY.recorded.pending).not.toBe(MODE_COPY.narrated.pending);
  });
});
