import { describe, expect, it } from "vitest";
import {
  defaultMapLayerState,
  layerIsEnabled,
  mapLayersForRole,
  publicMapLayers,
} from "../src/components/map/mapLayers";

describe("role-based default map layers", () => {
  it("shows disasters and victim requests for admin and officer", () => {
    expect(defaultMapLayerState("ADMIN")).toMatchObject({
      disasters: true,
      victims: true,
      zones: false,
      shelters: false,
      weather: false,
      inventory: false,
    });
    expect(defaultMapLayerState("OFFICER")).toMatchObject({
      disasters: true,
      victims: true,
      zones: false,
      shelters: false,
      weather: false,
      inventory: false,
    });
  });

  it("shows disasters only for public users and guests", () => {
    expect(defaultMapLayerState("PUBLIC")).toMatchObject({
      disasters: true,
      victims: false,
      zones: false,
      shelters: false,
      weather: false,
      inventory: false,
    });
    expect(defaultMapLayerState(null)).toMatchObject({
      disasters: true,
      victims: false,
      zones: false,
      shelters: false,
      weather: false,
      inventory: false,
    });
  });

  it("keeps victim and inventory controls off maps that the role cannot use", () => {
    expect(mapLayersForRole(null, ["disasters", "victims", "inventory", "zones"])).toEqual(["disasters", "zones"]);
    expect(mapLayersForRole("PUBLIC", ["disasters", "victims", "inventory"])).toEqual(["disasters"]);
    expect(mapLayersForRole("OFFICER", ["disasters", "victims", "inventory"])).toEqual([
      "disasters",
      "victims",
      "inventory",
    ]);
    expect(mapLayersForRole("ADMIN", publicMapLayers)).toEqual(["disasters", "zones", "shelters", "weather"]);
  });

  it("never treats victim or inventory layers as enabled for unauthorized roles", () => {
    const enabled = { disasters: true, victims: true, inventory: true };
    expect(layerIsEnabled(enabled, "victims", null)).toBe(false);
    expect(layerIsEnabled(enabled, "inventory", "PUBLIC")).toBe(false);
    expect(layerIsEnabled(enabled, "victims", "OFFICER")).toBe(true);
    expect(layerIsEnabled(enabled, "disasters", null)).toBe(true);
  });
});
