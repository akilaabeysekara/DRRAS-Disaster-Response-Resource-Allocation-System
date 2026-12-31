import { describe, expect, it } from "vitest";
import { detailsHref, featureFromMarker, loadMapFeatureDetails } from "../src/lib/mapFeature";

describe("map feature identity", () => {
  it("reads the entity from an explicit marker reference", () => {
    expect(featureFromMarker({
      id: "zone-abc",
      latitude: 6.9,
      longitude: 79.8,
      entityType: "zone",
      entityId: "b22ce00f-0001-4000-8000-000000000001",
    })).toEqual({ type: "zone", id: "b22ce00f-0001-4000-8000-000000000001" });
  });

  it("parses request markers used on the staff request map", () => {
    expect(featureFromMarker({
      id: "request-b22ce010-0001-4000-8000-000000000001",
      latitude: 6.9,
      longitude: 79.8,
    })).toEqual({ type: "victim", id: "b22ce010-0001-4000-8000-000000000001" });
  });

  it("ignores a selected map point that is not a stored record", () => {
    expect(featureFromMarker({
      id: "selected-point",
      latitude: 6.9,
      longitude: 79.8,
    })).toBeNull();
  });
});

describe("map feature detail routes", () => {
  it("opens the existing situation, weather, request, and stock pages", () => {
    expect(detailsHref({ type: "disaster", id: "d1" }, false)).toBe("/operations?tab=disasters&id=d1");
    expect(detailsHref({ type: "zone", id: "z1" }, false)).toBe("/operations?tab=disasters&zone=z1");
    expect(detailsHref({ type: "shelter", id: "s1" }, false)).toBe("/operations?tab=shelters&id=s1");
    expect(detailsHref({ type: "weather", id: "w1" }, false)).toBe("/weather?id=w1");
    expect(detailsHref({ type: "victim", id: "v1" }, true)).toBe("/victim-requests?tab=queue&id=v1");
    expect(detailsHref({ type: "inventory", id: "i1" }, true)).toBe("/resources?tab=stock&id=i1");
  });

  it("hides staff-only detail routes from the public", () => {
    expect(detailsHref({ type: "victim", id: "v1" }, false)).toBeNull();
    expect(detailsHref({ type: "inventory", id: "i1" }, false)).toBeNull();
  });

  it("refuses to load victim or inventory details for unauthorized users", async () => {
    await expect(loadMapFeatureDetails({
      id: "victim-v1",
      latitude: 6.9,
      longitude: 79.8,
      entityType: "victim",
      entityId: "v1",
    }, false)).rejects.toThrow("Victim request details are available to officers and administrators only.");
    await expect(loadMapFeatureDetails({
      id: "inventory-i1",
      latitude: 6.9,
      longitude: 79.8,
      entityType: "inventory",
      entityId: "i1",
    }, false)).rejects.toThrow("Inventory details are available to officers and administrators only.");
  });
});
