export type LocationAccuracy = "EXACT" | "APPROXIMATE" | "UNKNOWN" | "DISASTER_AREA";
export type LocationSource = "DEVICE_GPS" | "MANUAL_MAP";

export type LocationChoice = {
  accuracy: LocationAccuracy;
  source: LocationSource | "";
  latitude: string;
  longitude: string;
};

export function victimLocationBody(choice: LocationChoice): Record<string, unknown> {
  if (choice.accuracy === "UNKNOWN" || choice.accuracy === "DISASTER_AREA") {
    return { locationAccuracy: choice.accuracy };
  }

  const latitudeText = choice.latitude.trim();
  const longitudeText = choice.longitude.trim();
  if (!latitudeText || !longitudeText) {
    throw new Error("Select a location on the map or use device GPS.");
  }
  const latitude = Number(latitudeText);
  const longitude = Number(longitudeText);
  if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) {
    throw new Error("Select a location on the map or use device GPS.");
  }
  if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
    throw new Error("Latitude or longitude is outside the valid range.");
  }
  if (choice.source !== "DEVICE_GPS" && choice.source !== "MANUAL_MAP") {
    throw new Error("Choose device GPS or a map selection.");
  }

  return {
    locationAccuracy: choice.accuracy,
    locationSource: choice.source,
    latitude,
    longitude,
  };
}
