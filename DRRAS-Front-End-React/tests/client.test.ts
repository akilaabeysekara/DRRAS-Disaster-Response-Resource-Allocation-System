import { describe, expect, it } from "vitest";
import { placeFromPoint } from "../src/lib/districts";
import { addressFromNominatim, formatMapAddress } from "../src/lib/mapAddress";
import { passwordAccepted } from "../src/lib/passwordPolicy";
import { victimLocationBody } from "../src/lib/victimLocation";
import { errorMessage } from "../src/lib/api";

describe("password policy", () => {
  it("accepts a mixed password in range", () => {
    expect(passwordAccepted("shelter-map-19")).toBe(true);
  });

  it("rejects short and single-class passwords", () => {
    expect(passwordAccepted("short1")).toBe(false);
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
});
