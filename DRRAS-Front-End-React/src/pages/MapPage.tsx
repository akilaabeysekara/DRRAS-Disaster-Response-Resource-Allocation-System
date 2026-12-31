import { useMemo, useState } from "react";
import LeafletMap, { type MapMarker } from "../components/map/LeafletMap";
import {
  allMapLayers,
  layerIsEnabled,
  legendItems,
  mapLayerStyle,
  phrase,
  publicMapLayers,
  titleCase,
} from "../components/map/mapLayers";
import { inputClass } from "../components/ui/FormBits";
import { useAnnounce } from "../lib/alerts";
import { useAuth } from "../context/AuthContext";
import { isStaff } from "../lib/roles";
import { useMapLayers } from "../lib/useMapLayers";
import { useQuery } from "../lib/useQuery";

type VictimMarker = { id: string; latitude: number; longitude: number; emergencyType: string; priorityLevel?: string; status: string; numberOfPeople: number };
type ZoneMarker = { id: string; zoneName: string; latitude: number; longitude: number; boundaryGeoJson?: string; effectiveRiskLevel?: string };
type DisasterMarker = { id: string; disasterType: string; status: string; latitude: number; longitude: number; severity?: string };
type ShelterMarker = { id: string; latitude: number; longitude: number; status: string; availableBeds?: number; district?: string; province?: string };
type WeatherMarker = { id: string; latitude: number; longitude: number; temperature: number; rainfall: number; windSpeed: number };
type InventoryMarker = { id: string; latitude: number; longitude: number; district?: string; province?: string; resourceName?: string; resourceType?: string; availableQuantity?: number };

export default function MapPage() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const { enabled, visibleLayers, toggleLayer, role } = useMapLayers(staff ? allMapLayers : publicMapLayers);
  const [latitude, setLatitude] = useState("");
  const [longitude, setLongitude] = useState("");
  const [radiusKm, setRadiusKm] = useState("");
  const [areaOpen, setAreaOpen] = useState(false);

  const query = useMemo(() => {
    const params = new URLSearchParams();
    if (latitude && longitude && radiusKm) {
      params.set("latitude", latitude);
      params.set("longitude", longitude);
      params.set("radiusKm", radiusKm);
    } else {
      params.set("minLatitude", "5.9");
      params.set("maxLatitude", "9.9");
      params.set("minLongitude", "79.6");
      params.set("maxLongitude", "81.9");
    }
    const suffix = params.toString();
    return suffix ? `?${suffix}` : "";
  }, [latitude, longitude, radiusKm]);

  const victims = useQuery<VictimMarker[]>(layerIsEnabled(enabled, "victims", role) ? `/api/v1/geo-map/victims${query}` : null);
  const zones = useQuery<ZoneMarker[]>(layerIsEnabled(enabled, "zones", role) ? `/api/v1/geo-map/zones${query}` : null);
  const disasters = useQuery<DisasterMarker[]>(layerIsEnabled(enabled, "disasters", role) ? `/api/v1/geo-map/disasters${query}` : null);
  const shelters = useQuery<ShelterMarker[]>(layerIsEnabled(enabled, "shelters", role) ? `/api/v1/geo-map/shelters${query}` : null);
  const weather = useQuery<WeatherMarker[]>(layerIsEnabled(enabled, "weather", role) ? `/api/v1/geo-map/weather${query}` : null);
  const inventory = useQuery<InventoryMarker[]>(layerIsEnabled(enabled, "inventory", role) ? `/api/v1/geo-map/inventory${query}` : null);

  const markers = useMemo<MapMarker[]>(() => {
    const next: MapMarker[] = [];
    (victims.data ?? []).forEach((item) => next.push({
      id: `victim-${item.id}`,
      entityType: "victim",
      entityId: item.id,
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.victims.color,
      kind: "Request",
      label: `Request ${item.emergencyType} · ${item.status} · ${item.priorityLevel ?? "unscored"} · ${item.numberOfPeople} people`,
      title: `${titleCase(item.emergencyType, "Emergency")} request`,
      detail: `Open request, currently ${phrase(item.status, "unspecified")}. Priority ${phrase(item.priorityLevel, "not set")}. ${item.numberOfPeople} ${item.numberOfPeople === 1 ? "person needs" : "people need"} help at this point.`,
    }));
    (zones.data ?? []).forEach((item) => next.push({
      id: `zone-${item.id}`,
      entityType: "zone",
      entityId: item.id,
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.zones.color,
      kind: "Zone",
      label: `${item.zoneName} · risk ${item.effectiveRiskLevel ?? "UNASSESSED"}`,
      title: item.zoneName,
      detail: `Disaster zone. Current risk is ${phrase(item.effectiveRiskLevel, "unassessed")}. The yellow shape is the zone boundary.`,
      polygon: item.boundaryGeoJson,
    }));
    (disasters.data ?? []).forEach((item) => next.push({
      id: `disaster-${item.id}`,
      entityType: "disaster",
      entityId: item.id,
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.disasters.color,
      kind: "Disaster",
      label: `${item.disasterType} · ${item.status} · ${item.severity ?? "severity not set"}`,
      title: `${titleCase(item.disasterType, "Disaster")} disaster`,
      detail: `Status ${phrase(item.status, "unknown")}, severity ${phrase(item.severity, "not set")}. This pin is the disaster event.`,
    }));
    (shelters.data ?? []).forEach((item) => next.push({
      id: `shelter-${item.id}`,
      entityType: "shelter",
      entityId: item.id,
      latitude: item.latitude,
      longitude: item.longitude,
      district: item.district,
      province: item.province,
      color: mapLayerStyle.shelters.color,
      kind: "Shelter",
      label: `Shelter ${item.status} · ${item.availableBeds ?? 0} beds free · ${item.district ?? ""}`,
      title: "Shelter",
      detail: `${titleCase(item.status, "Unknown status")}${item.district ? ` in ${item.district}` : ""}. ${item.availableBeds ?? 0} beds are still free.`,
    }));
    (weather.data ?? []).forEach((item) => next.push({
      id: `weather-${item.id}`,
      entityType: "weather",
      entityId: item.id,
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.weather.color,
      kind: "Weather",
      label: `${item.temperature}°C · rain ${item.rainfall} · wind ${item.windSpeed}`,
      title: "Weather reading",
      detail: `${item.temperature}°C, rainfall ${item.rainfall}, wind ${item.windSpeed}. This is the latest observation at this place.`,
    }));
    (inventory.data ?? []).forEach((item) => next.push({
      id: `inventory-${item.id}`,
      entityType: "inventory",
      entityId: item.id,
      latitude: item.latitude,
      longitude: item.longitude,
      district: item.district,
      province: item.province,
      color: mapLayerStyle.inventory.color,
      kind: "Inventory",
      label: `${item.resourceName ?? "Resource"} · ${item.availableQuantity ?? 0} available`,
      title: item.resourceName?.trim() || "Inventory",
      detail: `${titleCase(item.resourceType, "Resource")}${item.district ? ` in ${item.district}` : ""}. ${item.availableQuantity ?? 0} units are available.`,
    }));
    return next;
  }, [victims.data, zones.data, disasters.data, shelters.data, weather.data, inventory.data]);

  const queries = staff
    ? [victims, zones, disasters, shelters, weather, inventory]
    : [zones, disasters, shelters, weather];
  const loading = queries.some((item) => item.loading);
  const error = queries.find((item) => item.error)?.error ?? "";
  useAnnounce(error);

  const status = error
    ? error
    : loading
      ? "Loading map layers…"
      : markers.length === 0
        ? "No ongoing records match the selected layers."
        : "";

  return (
    <div className="flex h-[calc(100dvh-4rem)] w-full flex-col p-2">
      <div className="relative min-h-0 w-full flex-1">
        <h1 className="sr-only">Operations map</h1>
        <LeafletMap
          markers={markers}
          className="h-full rounded-lg"
          legend={legendItems(visibleLayers, enabled)}
          onToggleLayer={toggleLayer}
          status={status}
        />
        {staff && (
          <div className="absolute bottom-8 right-3 z-[500] w-[min(18rem,calc(100%-1.5rem))]">
            <button
              type="button"
              className="ml-auto flex h-10 items-center rounded-lg bg-white/95 px-3 text-sm font-medium text-slate-700 shadow-md ring-1 ring-slate-200/80 dark:bg-slate-900/95 dark:text-slate-200 dark:ring-slate-700"
              aria-expanded={areaOpen}
              onClick={() => setAreaOpen((open) => !open)}
            >
              Search area
            </button>
            {areaOpen && (
              <div className="mt-2 space-y-2 rounded-xl bg-white/95 p-3 shadow-lg ring-1 ring-slate-200/80 dark:bg-slate-900/95 dark:ring-slate-700">
                <label className="block text-xs font-medium text-slate-600 dark:text-slate-300">
                  Latitude
                  <input className={`${inputClass} mt-1`} value={latitude} onChange={(event) => setLatitude(event.target.value)} />
                </label>
                <label className="block text-xs font-medium text-slate-600 dark:text-slate-300">
                  Longitude
                  <input className={`${inputClass} mt-1`} value={longitude} onChange={(event) => setLongitude(event.target.value)} />
                </label>
                <label className="block text-xs font-medium text-slate-600 dark:text-slate-300">
                  Radius km
                  <input className={`${inputClass} mt-1`} value={radiusKm} onChange={(event) => setRadiusKm(event.target.value)} />
                </label>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
