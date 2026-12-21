import { describe, expect, it } from "vitest";
import { victimLocationBody } from "../src/lib/victimLocation";
import {
  deviceLocationOptions,
  locationFailureMessage,
  requestDeviceLocation,
  type DeviceFix,
  type GeoError,
  type GeoSource,
  type LocationGate,
} from "../src/lib/deviceLocation";

function deferred() {
  let success: (position: { coords: { latitude: number; longitude: number } }) => void = () => undefined;
  let failure: (error: GeoError) => void = () => undefined;
  const calls: PositionOptions[] = [];
  const source: GeoSource = {
    getCurrentPosition: (onSuccess, onFailure, options) => {
      success = onSuccess;
      failure = onFailure;
      calls.push(options);
    },
  };
  return { source, calls, finish: () => success, fail: () => failure };
}

describe("device location", () => {
  it("returns a GPS fix from one high-accuracy request", async () => {
    const pending = deferred();
    const fix = requestDeviceLocation(pending.source, true);
    expect(pending.calls).toEqual([deviceLocationOptions]);
    expect(deviceLocationOptions.enableHighAccuracy).toBe(true);
    expect(deviceLocationOptions.timeout).toBe(20_000);
    pending.finish()({ coords: { latitude: 6.9271, longitude: 79.8612 } });
    await expect(fix).resolves.toEqual({ ok: true, latitude: 6.9271, longitude: 79.8612 });
  });

  it("explains a blocked browser permission", () => {
    expect(locationFailureMessage({ code: 1, message: "User denied Geolocation" })).toEqual({
      reason: "denied",
      message: expect.stringMatching(/browser site settings/i),
    });
  });

  it("explains an Android overlay that hides the permission prompt", () => {
    expect(locationFailureMessage({
      code: 1,
      message: "Can't show the permission dialog because another app is drawing over the screen",
    }).message).toMatch(/floating apps or accessibility overlays/i);
  });

  it("separates an unavailable position from a timeout", async () => {
    const unavailable = deferred();
    const missed = requestDeviceLocation(unavailable.source, true);
    unavailable.fail()({ code: 2, message: "Position unavailable" });
    await expect(missed).resolves.toMatchObject({ ok: false, reason: "unavailable" });

    const timedOut = deferred();
    const slow = requestDeviceLocation(timedOut.source, true);
    timedOut.fail()({ code: 3, message: "Timeout expired" });
    await expect(slow).resolves.toMatchObject({ ok: false, reason: "timeout" });
  });

  it("does not call the browser when location is unsupported or the page is insecure", async () => {
    const pending = deferred();
    await expect(requestDeviceLocation(undefined, true)).resolves.toMatchObject({ ok: false, reason: "unsupported" });
    await expect(requestDeviceLocation(pending.source, false)).resolves.toMatchObject({ ok: false, reason: "insecure" });
    expect(pending.calls).toHaveLength(0);
  });

  it("keeps a manual map point usable after GPS is refused", async () => {
    const pending = deferred();
    const fix = requestDeviceLocation(pending.source, true);
    pending.fail()({ code: 1 });
    const denied = await fix;
    expect(denied.ok).toBe(false);
    expect(victimLocationBody({
      accuracy: "EXACT",
      source: "MANUAL_MAP",
      latitude: "6.9271",
      longitude: "79.8612",
    }).locationSource).toBe("MANUAL_MAP");
  });

  it("shares one browser request between duplicate clicks", async () => {
    const pending = deferred();
    const gate: LocationGate = { current: null };
    const first = requestDeviceLocation(pending.source, true, gate);
    const second = requestDeviceLocation(pending.source, true, gate);
    expect(first).toBe(second);
    expect(pending.calls).toHaveLength(1);
    pending.finish()({ coords: { latitude: 7.29, longitude: 80.63 } });
    const [left, right] = await Promise.all([first, second]);
    expect(left).toEqual(right);
    expect(gate.current).toBeNull();

    const again = deferred();
    const next = requestDeviceLocation(again.source, true, gate);
    expect(again.calls).toHaveLength(1);
    again.finish()({ coords: { latitude: 6.05, longitude: 80.22 } });
    const repeated: DeviceFix = await next;
    expect(repeated).toEqual({ ok: true, latitude: 6.05, longitude: 80.22 });
  });
});
