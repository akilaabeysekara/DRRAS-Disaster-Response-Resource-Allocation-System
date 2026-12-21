export const GPS_TIMEOUT_MS = 20_000;
export const GPS_MAXIMUM_AGE_MS = 60_000;

export const deviceLocationOptions: PositionOptions = {
  enableHighAccuracy: true,
  timeout: GPS_TIMEOUT_MS,
  maximumAge: GPS_MAXIMUM_AGE_MS,
};

export type DeviceFix =
  | { ok: true; latitude: number; longitude: number }
  | { ok: false; reason: "unsupported" | "insecure" | "denied" | "unavailable" | "timeout"; message: string };

export type GeoError = { code: number; message?: string };

export type GeoSource = {
  getCurrentPosition: (
    success: (position: { coords: { latitude: number; longitude: number } }) => void,
    failure: (error: GeoError) => void,
    options: PositionOptions,
  ) => void;
};

export type LocationGate = { current: Promise<DeviceFix> | null };

const deniedMessage = "Location access is blocked. In the browser site settings, allow Location for this page, and turn on the phone's system Location. Then press the button again. You can also choose the point on the map.";
const overlayMessage = "Android could not show the location prompt because another app is drawing over the screen. Close floating apps or accessibility overlays, then press the button again. You can also choose the point on the map.";
const unavailableMessage = "The device could not find a position. Turn on system location services and try again, or choose the point on the map.";
const timeoutMessage = "The location request timed out. Try again in an open area, or choose the point on the map.";
const unsupportedMessage = "This browser does not provide device location. Choose the point on the map.";
const insecureMessage = "Location can be read only on a secure page (HTTPS or localhost). Choose the point on the map.";

export function locationFailureMessage(error: GeoError): Pick<Extract<DeviceFix, { ok: false }>, "reason" | "message"> {
  const detail = (error.message ?? "").toLowerCase();
  if (error.code === 1) {
    if (/overlay|drawing over|draw over|display over|other apps/.test(detail)) {
      return { reason: "denied", message: overlayMessage };
    }
    return { reason: "denied", message: deniedMessage };
  }
  if (error.code === 3) {
    return { reason: "timeout", message: timeoutMessage };
  }
  return { reason: "unavailable", message: unavailableMessage };
}

export function requestDeviceLocation(
  source: GeoSource | null | undefined,
  secureContext: boolean,
  gate: LocationGate = { current: null },
): Promise<DeviceFix> {
  if (gate.current) {
    return gate.current;
  }
  const request = readOnce(source, secureContext).finally(() => {
    if (gate.current === request) {
      gate.current = null;
    }
  });
  gate.current = request;
  return request;
}

const browserGate: LocationGate = { current: null };

export function readCurrentDeviceLocation(): Promise<DeviceFix> {
  const geolocation = typeof navigator === "undefined" ? undefined : navigator.geolocation;
  const secure = typeof window !== "undefined" && window.isSecureContext;
  return requestDeviceLocation(geolocation, secure, browserGate);
}

function readOnce(source: GeoSource | null | undefined, secureContext: boolean): Promise<DeviceFix> {
  if (!secureContext) {
    return Promise.resolve({ ok: false, reason: "insecure", message: insecureMessage });
  }
  if (!source) {
    return Promise.resolve({ ok: false, reason: "unsupported", message: unsupportedMessage });
  }
  return new Promise((resolve) => {
    source.getCurrentPosition(
      (position) => {
        const { latitude, longitude } = position.coords;
        if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) {
          resolve({ ok: false, reason: "unavailable", message: unavailableMessage });
          return;
        }
        resolve({ ok: true, latitude, longitude });
      },
      (error) => resolve({ ok: false, ...locationFailureMessage(error) }),
      deviceLocationOptions,
    );
  });
}
