import { describe, expect, it } from "vitest";
import { placeFromPoint } from "../src/lib/districts";
import { addressFromNominatim, formatMapAddress } from "../src/lib/mapAddress";
import { passwordAccepted } from "../src/lib/passwordPolicy";
import { victimLocationBody } from "../src/lib/victimLocation";
import { api, apiRequestUrl, errorMessage } from "../src/lib/api";
import { rowsOf } from "../src/lib/records";
import { urgentFirst } from "../src/lib/urgency";
import { canSee } from "../src/lib/roles";
import { acknowledgementType, handoverReason, label, remainderDisposition, riskLevel } from "../src/lib/catalog";

describe("urgent lists", () => {
  it("leads with active records and puts high risk first within a status", () => {
    const rows = urgentFirst([
      { id: "resolved", status: "RESOLVED", severity: "LOW" },
      { id: "active-medium", status: "ACTIVE", severity: "MEDIUM" },
      { id: "contained-high", status: "CONTAINED", severity: "HIGH" },
      { id: "active-high", status: "ACTIVE", severity: "HIGH" },
      { id: "dismissed-high", status: "DISMISSED", severity: "HIGH" },
      { id: "active-low", status: "ACTIVE", severity: "LOW" },
    ]);
    expect(rows.map((row) => row.id)).toEqual([
      "active-high",
      "active-medium",
      "active-low",
      "contained-high",
      "dismissed-high",
      "resolved",
    ]);
  });

  it("leads a risk list with critical and high", () => {
    const rows = urgentFirst([
      { id: "low", riskLevel: "LOW" },
      { id: "critical", riskLevel: "CRITICAL" },
      { id: "medium", riskLevel: "MEDIUM" },
      { id: "high", riskLevel: "HIGH" },
    ]);
    expect(rows.map((row) => row.id)).toEqual(["critical", "high", "medium", "low"]);
  });

  it("leaves a history list in its original order", () => {
    const rows = urgentFirst([
      { id: "1", previousLevel: "LOW", newLevel: "HIGH" },
      { id: "2", previousLevel: "HIGH", newLevel: "CRITICAL" },
    ]);
    expect(rows.map((row) => row.id)).toEqual(["1", "2"]);
  });

  it("does not sort a non-array payload", () => {
    expect(urgentFirst("<!doctype html>" as unknown as { id: string }[])).toEqual([]);
    expect(urgentFirst(null)).toEqual([]);
  });
});

describe("enum labels", () => {
  it("turns backend codes into readable words", () => {
    expect(label("DEVICE_GPS")).toBe("Device GPS");
    expect(label("OFFICER_AUTHORIZED")).toBe("Officer Authorized");
    expect(label("NGO")).toBe("NGO");
    expect(label(undefined)).toBe("-");
  });

  it("keeps handover choices aligned with the server", () => {
    expect(acknowledgementType).toEqual(["RECIPIENT", "OFFICER_AUTHORIZED"]);
    expect(handoverReason).toContain("RECIPIENT_REFUSED");
    expect(remainderDisposition).toEqual(["RETURN_TO_STOCK", "WRITE_OFF"]);
    expect(riskLevel[0]).toBe("UNASSESSED");
  });
});

describe("password policy", () => {
  it("accepts a mixed password in range", () => {
    expect(passwordAccepted("shelter-map-19")).toBe(true);
    expect(passwordAccepted("short1")).toBe(true);
  });

  it("rejects short and single-class passwords", () => {
    expect(passwordAccepted("ab12")).toBe(false);
    expect(passwordAccepted("letters-only-here")).toBe(false);
    expect(passwordAccepted("123456789012")).toBe(false);
  });
});

describe("victim location", () => {
  it("omits coordinates for an unknown area", () => {
    expect(victimLocationBody({
      accuracy: "UNKNOWN",
      source: "",
      latitude: "",
      longitude: "",
    })).toEqual({ locationAccuracy: "UNKNOWN" });
  });

  it("sends a device GPS point", () => {
    expect(victimLocationBody({
      accuracy: "EXACT",
      source: "DEVICE_GPS",
      latitude: "6.9271",
      longitude: "79.8612",
    })).toEqual({
      locationAccuracy: "EXACT",
      locationSource: "DEVICE_GPS",
      latitude: 6.9271,
      longitude: 79.8612,
    });
  });

  it("requires a point for an exact location", () => {
    expect(() => victimLocationBody({
      accuracy: "EXACT",
      source: "MANUAL_MAP",
      latitude: "",
      longitude: "",
    })).toThrow(/location/);
  });
});

describe("map place", () => {
  it("fills the southern coast pin with Galle", () => {
    expect(placeFromPoint(5.97668, 80.32928)).toEqual({ district: "Galle", province: "Southern" });
  });

  it("fills Colombo and leaves a distant point empty", () => {
    expect(placeFromPoint(6.9271, 79.8612)).toEqual({ district: "Colombo", province: "Western" });
    expect(placeFromPoint(8.5241, 76.9366)).toBeNull();
  });
});

describe("map address", () => {
  it("keeps the road, GN division, district, and province editable as one address", () => {
    expect(formatMapAddress({
      road: "Galle Road",
      gramaNiladhari: "Kollupitiya",
      district: "Colombo",
      province: "Western",
    })).toBe("Galle Road, Kollupitiya GN, Colombo, Western");
  });

  it("reads a coastal village and a city road from the map response", () => {
    expect(addressFromNominatim({
      address: { village: "Kathaluwa", state_district: "Galle District", state: "Southern Province" },
    })).toEqual({
      address: "Kathaluwa GN, Galle, Southern",
      district: "Galle",
      province: "Southern",
    });
    expect(addressFromNominatim({
      address: {
        road: "Galle Road",
        suburb: "Kollupitiya",
        village: "Slave Island",
        state_district: "Colombo District",
        state: "Western Province",
      },
    })).toEqual({
      address: "Galle Road, Kollupitiya GN, Colombo, Western",
      district: "Colombo",
      province: "Western",
    });
  });
});

describe("api errors", () => {
  it("includes field validation messages", () => {
    expect(errorMessage({
      message: "Validation failed",
      data: { phone: "Invalid phone number format" },
    }, "fallback")).toBe("Validation failed: Invalid phone number format");
  });

  it("preserves the password-reset message for unknown email addresses", () => {
    expect(errorMessage({ message: "This email is not registered" }, "fallback"))
      .toBe("This email is not registered");
  });

  it("keeps development requests on the Vite proxy path", () => {
    expect(apiRequestUrl("/api/v1/alerts/active")).toBe("/api/v1/alerts/active");
  });

  it("rejects an HTML success response instead of treating it as API data", async () => {
    const fetchMock = async () => new Response("<!doctype html><html></html>", {
      status: 200,
      headers: { "Content-Type": "text/html" },
    });
    const originalFetch = globalThis.fetch;
    const originalStorage = globalThis.sessionStorage;
    globalThis.fetch = fetchMock as typeof fetch;
    Object.defineProperty(globalThis, "sessionStorage", {
      configurable: true,
      value: { getItem: () => null, setItem: () => undefined, removeItem: () => undefined },
    });
    try {
      await expect(api("/api/v1/alerts/active")).rejects.toThrow(/unexpected response/);
    } finally {
      globalThis.fetch = originalFetch;
      Object.defineProperty(globalThis, "sessionStorage", {
        configurable: true,
        value: originalStorage,
      });
    }
  });
});

describe("roles and pages", () => {
  it("hides staff navigation from a public account", () => {
    expect(canSee("staff", "PUBLIC")).toBe(false);
    expect(canSee("admin", "OFFICER")).toBe(false);
    expect(canSee("staff", "OFFICER")).toBe(true);
    expect(canSee("admin", "ADMIN")).toBe(true);
    expect(canSee("anyone", null)).toBe(true);
  });

  it("reads both list and page payloads", () => {
    expect(rowsOf([{ id: "a" }])).toEqual([{ id: "a" }]);
    expect(rowsOf({ content: [{ id: "b" }], page: 0, size: 8, totalElements: 1, totalPages: 1, first: true, last: true })).toEqual([{ id: "b" }]);
    expect(rowsOf(null)).toEqual([]);
    expect(rowsOf("<!doctype html>" as unknown as { id: string }[])).toEqual([]);
  });
});
