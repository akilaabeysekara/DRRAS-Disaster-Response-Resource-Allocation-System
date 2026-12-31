import { api } from "./api";
import { label, when } from "./catalog";
import { formatUuid } from "./identifiers";

export type MapEntityType = "disaster" | "zone" | "shelter" | "victim" | "weather" | "inventory";

export type MapFeatureRef = {
  type: MapEntityType;
  id: string;
};

export type MapFeatureMarker = {
  id: string;
  latitude: number;
  longitude: number;
  entityType?: MapEntityType;
  entityId?: string;
  district?: string;
  province?: string;
};

export type MapFeatureField = {
  label: string;
  value: string;
  tone?: string;
};

export type MapFeatureDetails = {
  type: MapEntityType | "point";
  id: string;
  kind: string;
  title: string;
  fields: MapFeatureField[];
  detailsHref: string | null;
};

type DisasterRecord = {
  id: string;
  disasterType?: string;
  description?: string;
  startTime?: string;
  severity?: string;
  status?: string;
  locationId?: string;
  createdAt?: string;
};

type ZoneRecord = {
  id: string;
  zoneName?: string;
  affectedPopulation?: number;
  vulnerabilityLevel?: string;
  riskScore?: number;
  riskLevel?: string;
  disasterEventId?: string;
  locationId?: string;
};

type ShelterRecord = {
  id: string;
  name?: string;
  capacity?: number;
  currentOccupancy?: number;
  availableCapacity?: number;
  facilities?: string;
  status?: string;
  contactNumber?: string;
  locationId?: string;
};

type VictimRecord = {
  id: string;
  emergencyType?: string;
  assistanceType?: string;
  description?: string;
  numberOfPeople?: number;
  condition?: string;
  priorityLevel?: string;
  status?: string;
  district?: string;
  province?: string;
  latitude?: number;
  longitude?: number;
  createdAt?: string;
};

type WeatherRecord = {
  id: string;
  temperature?: number;
  rainfall?: number;
  windSpeed?: number;
  humidity?: number;
  recordedAt?: string;
  address?: string;
  district?: string;
  province?: string;
};

type InventoryRecord = {
  id: string;
  quantityAvailable?: number;
  quantityReserved?: number;
  quantityFree?: number;
  resourceId?: string;
};

type ResourceRecord = {
  id: string;
  name?: string;
  unit?: string;
  type?: string;
};

type PlaceRecord = {
  address?: string;
  district?: string;
  province?: string;
  latitude?: number;
  longitude?: number;
};

const prefixes: Record<string, MapEntityType> = {
  disaster: "disaster",
  zone: "zone",
  shelter: "shelter",
  victim: "victim",
  request: "victim",
  weather: "weather",
  inventory: "inventory",
};

export function featureFromMarker(marker: MapFeatureMarker): MapFeatureRef | null {
  if (marker.entityType && marker.entityId?.trim()) {
    return { type: marker.entityType, id: marker.entityId.trim() };
  }
  const split = marker.id.indexOf("-");
  if (split <= 0) {
    return null;
  }
  const type = prefixes[marker.id.slice(0, split)];
  const id = marker.id.slice(split + 1).trim();
  if (!type || !id) {
    return null;
  }
  return { type, id };
}

export function detailsHref(feature: MapFeatureRef, staff: boolean): string | null {
  if (feature.type === "disaster") {
    return `/operations?tab=disasters&id=${encodeURIComponent(feature.id)}`;
  }
  if (feature.type === "zone") {
    return `/operations?tab=disasters&zone=${encodeURIComponent(feature.id)}`;
  }
  if (feature.type === "shelter") {
    return `/operations?tab=shelters&id=${encodeURIComponent(feature.id)}`;
  }
  if (feature.type === "weather") {
    return `/weather?id=${encodeURIComponent(feature.id)}`;
  }
  if (feature.type === "victim") {
    return staff ? `/victim-requests?tab=queue&id=${encodeURIComponent(feature.id)}` : null;
  }
  if (feature.type === "inventory") {
    return staff ? `/resources?tab=stock&id=${encodeURIComponent(feature.id)}` : null;
  }
  return null;
}

function present(value: string | number | null | undefined): string | null {
  if (value == null) {
    return null;
  }
  const text = String(value).trim();
  return text ? text : null;
}

function addField(
  fields: MapFeatureField[],
  labelText: string,
  value: string | number | null | undefined,
  tone?: string,
): void {
  const text = present(value);
  if (!text) {
    return;
  }
  fields.push(tone ? { label: labelText, value: text, tone } : { label: labelText, value: text });
}

function addCount(fields: MapFeatureField[], labelText: string, value: number | null | undefined, suffix = ""): void {
  if (value == null || !Number.isFinite(value)) {
    return;
  }
  fields.push({ label: labelText, value: `${value}${suffix}` });
}

function coordinates(latitude: number | undefined, longitude: number | undefined): string | null {
  if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) {
    return null;
  }
  return `${latitude!.toFixed(5)}, ${longitude!.toFixed(5)}`;
}

function placeText(
  place: PlaceRecord | null,
  fallback: { district?: string; province?: string; latitude?: number; longitude?: number },
): string | null {
  const parts = [
    present(place?.address),
    present(place?.district) ?? present(fallback.district),
    present(place?.province) ?? present(fallback.province),
  ].filter((part, index, all): part is string => Boolean(part) && all.indexOf(part) === index);
  if (parts.length > 0) {
    return parts.join(", ");
  }
  return coordinates(place?.latitude ?? fallback.latitude, place?.longitude ?? fallback.longitude);
}

async function loadPlace(locationId: string | undefined, staff: boolean): Promise<PlaceRecord | null> {
  if (!staff || !locationId) {
    return null;
  }
  try {
    return await api<PlaceRecord>(`/api/v1/geo-locations/${locationId}`);
  } catch {
    return null;
  }
}

function kindLabel(type: MapEntityType): string {
  if (type === "disaster") return "Disaster";
  if (type === "zone") return "Zone";
  if (type === "shelter") return "Shelter";
  if (type === "victim") return "Request";
  if (type === "weather") return "Weather";
  return "Inventory";
}

export async function loadMapFeatureDetails(
  marker: MapFeatureMarker,
  staff: boolean,
): Promise<MapFeatureDetails> {
  const feature = featureFromMarker(marker);
  if (!feature) {
    return {
      type: "point",
      id: marker.id,
      kind: "Selected point",
      title: "Selected point",
      fields: coordinates(marker.latitude, marker.longitude)
        ? [{ label: "Coordinates", value: coordinates(marker.latitude, marker.longitude)! }]
        : [],
      detailsHref: null,
    };
  }

  const fields: MapFeatureField[] = [];
  const href = detailsHref(feature, staff);
  const fallbackPlace = {
    district: marker.district,
    province: marker.province,
    latitude: marker.latitude,
    longitude: marker.longitude,
  };

  if (feature.type === "disaster") {
    const disaster = await api<DisasterRecord>(`/api/v1/disaster-events/${feature.id}`);
    const place = await loadPlace(disaster.locationId, staff);
    const title = label(disaster.disasterType);
    addField(fields, "Type", title === "-" ? null : title);
    addField(fields, "Description", disaster.description);
    addField(fields, "Severity", disaster.severity ? label(disaster.severity) : null, "severity");
    addField(fields, "Status", disaster.status ? label(disaster.status) : null, "status");
    addField(fields, "Location", placeText(place, fallbackPlace));
    addField(fields, "Reported", disaster.startTime ? when(disaster.startTime) : disaster.createdAt ? when(disaster.createdAt) : null);
    addField(fields, "Reference", formatUuid(disaster.id));
    return { type: feature.type, id: feature.id, kind: kindLabel(feature.type), title, fields, detailsHref: href };
  }

  if (feature.type === "zone") {
    const zone = await api<ZoneRecord>(`/api/v1/disaster-zones/${feature.id}`);
    const [place, disaster] = await Promise.all([
      loadPlace(zone.locationId, staff),
      zone.disasterEventId
        ? api<DisasterRecord>(`/api/v1/disaster-events/${zone.disasterEventId}`).catch(() => null)
        : Promise.resolve(null),
    ]);
    const title = present(zone.zoneName) ?? "Disaster zone";
    addField(fields, "Risk", zone.riskLevel ? label(zone.riskLevel) : null, "risk");
    addField(fields, "Vulnerability", zone.vulnerabilityLevel ? label(zone.vulnerabilityLevel) : null, "vulnerability");
    addCount(fields, "Risk score", zone.riskScore);
    addCount(fields, "Affected population", zone.affectedPopulation);
    addField(fields, "Location", placeText(place, fallbackPlace));
    if (disaster) {
      addField(fields, "Disaster", label(disaster.disasterType) === "-" ? null : label(disaster.disasterType));
      addField(fields, "Disaster status", disaster.status ? label(disaster.status) : null, "status");
    }
    addField(fields, "Reference", formatUuid(zone.id));
    return { type: feature.type, id: feature.id, kind: kindLabel(feature.type), title, fields, detailsHref: href };
  }

  if (feature.type === "shelter") {
    const shelter = await api<ShelterRecord>(`/api/v1/shelters/${feature.id}`);
    const place = await loadPlace(shelter.locationId, staff);
    const title = present(shelter.name) ?? "Shelter";
    addField(fields, "Address", placeText(place, fallbackPlace));
    addCount(fields, "Capacity", shelter.capacity);
    addCount(fields, "Occupancy", shelter.currentOccupancy);
    addCount(fields, "Available spaces", shelter.availableCapacity);
    addField(fields, "Facilities", shelter.facilities);
    addField(fields, "Status", shelter.status ? label(shelter.status) : null, "status");
    if (staff) {
      addField(fields, "Contact", shelter.contactNumber);
    }
    addField(fields, "Reference", formatUuid(shelter.id));
    return { type: feature.type, id: feature.id, kind: kindLabel(feature.type), title, fields, detailsHref: href };
  }

  if (feature.type === "victim") {
    if (!staff) {
      throw new Error("Victim request details are available to officers and administrators only.");
    }
    const request = await api<VictimRecord>(`/api/v1/victim-requests/${feature.id}`);
    const title = `${label(request.emergencyType)} request`;
    addField(fields, "Reference", formatUuid(request.id));
    addField(fields, "Type", request.emergencyType ? label(request.emergencyType) : null);
    addField(fields, "Assistance", request.assistanceType ? label(request.assistanceType) : null);
    addField(fields, "Priority", request.priorityLevel ? label(request.priorityLevel) : "Unscored", "priority");
    addField(fields, "Description", request.description);
    addField(fields, "Location", placeText({
      district: request.district,
      province: request.province,
      latitude: request.latitude,
      longitude: request.longitude,
    }, fallbackPlace));
    addCount(fields, "People", request.numberOfPeople);
    addField(fields, "Condition", request.condition ? label(request.condition) : null, "condition");
    addField(fields, "Status", request.status ? label(request.status) : null, "status");
    addField(fields, "Submitted", request.createdAt ? when(request.createdAt) : null);
    return { type: feature.type, id: feature.id, kind: kindLabel(feature.type), title, fields, detailsHref: href };
  }

  if (feature.type === "weather") {
    const weather = await api<WeatherRecord>(`/api/v1/weather-data/${feature.id}`);
    const title = present(weather.district) ?? present(weather.address) ?? "Weather reading";
    addCount(fields, "Temperature", weather.temperature, "°C");
    addCount(fields, "Rainfall", weather.rainfall);
    addCount(fields, "Wind", weather.windSpeed);
    addCount(fields, "Humidity", weather.humidity, "%");
    addField(fields, "Location", placeText(weather, fallbackPlace));
    addField(fields, "Recorded", weather.recordedAt ? when(weather.recordedAt) : null);
    addField(fields, "Reference", formatUuid(weather.id));
    return { type: feature.type, id: feature.id, kind: kindLabel(feature.type), title, fields, detailsHref: href };
  }

  if (!staff) {
    throw new Error("Inventory details are available to officers and administrators only.");
  }

  const inventory = await api<InventoryRecord>(`/api/v1/inventory/${feature.id}`);
  const resource = inventory.resourceId
    ? await api<ResourceRecord>(`/api/v1/resources/${inventory.resourceId}`).catch(() => null)
    : null;
  const title = present(resource?.name) ?? "Inventory";
  addField(fields, "Resource", resource?.name);
  addField(fields, "Type", resource?.type ? label(resource.type) : null);
  addField(fields, "Unit", resource?.unit);
  addCount(fields, "Available", inventory.quantityAvailable);
  addCount(fields, "Reserved", inventory.quantityReserved);
  addCount(fields, "Free", inventory.quantityFree);
  addField(fields, "Location", placeText(null, fallbackPlace));
  addField(fields, "Reference", formatUuid(inventory.id));
  return { type: feature.type, id: feature.id, kind: kindLabel(feature.type), title, fields, detailsHref: href };
}
