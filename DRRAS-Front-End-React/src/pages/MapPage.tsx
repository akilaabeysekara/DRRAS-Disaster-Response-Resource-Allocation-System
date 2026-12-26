import { useMemo, useState } from "react";
import LeafletMap, { type MapMarker } from "../components/map/LeafletMap";
import { legendItems, mapLayerStyle, phrase, titleCase, type MapLayerId } from "../components/map/mapLayers";
import { inputClass } from "../components/ui/FormBits";
import { useAnnounce } from "../lib/alerts";
import { useAuth } from "../context/AuthContext";
import { isStaff } from "../lib/roles";
import { useQuery } from "../lib/useQuery";

type VictimMarker = { id: string; latitude: number; longitude: number; emergencyType: string; priorityLevel?: string; status: string; numberOfPeople: number };
type ZoneMarker = { id: string; zoneName: string; latitude: number; longitude: number; boundaryGeoJson?: string; effectiveRiskLevel?: string };
type DisasterMarker = { id: string; disasterType: string; status: string; latitude: number; longitude: number; severity?: string };
type ShelterMarker = { id: string; latitude: number; longitude: number; status: string; availableBeds?: number; district?: string };
type WeatherMarker = { id: string; latitude: number; longitude: number; temperature: number; rainfall: number; windSpeed: number };
type InventoryMarker = { id: string; latitude: number; longitude: number; district?: string; resourceName?: string; resourceType?: string; availableQuantity?: number };

const publicLayers = ["disasters", "zones", "shelters", "weather"] as const;
const staffLayers = ["victims", "inventory"] as const;
const layers = [...publicLayers, ...staffLayers] as const;

export default function MapPage() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const [enabled, setEnabled] = useState<Record<MapLayerId, boolean>>({
    victims: true,
    zones: true,
    disasters: true,
    shelters: true,
    weather: true,
    inventory: true,
  });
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

  const victims = useQuery<VictimMarker[]>(staff && enabled.victims ? `/api/v1/geo-map/victims${query}` : null);
  const zones = useQuery<ZoneMarker[]>(enabled.zones ? `/api/v1/geo-map/zones${query}` : null);
  const disasters = useQuery<DisasterMarker[]>(enabled.disasters ? `/api/v1/geo-map/disasters${query}` : null);
  const shelters = useQuery<ShelterMarker[]>(enabled.shelters ? `/api/v1/geo-map/shelters${query}` : null);
  const weather = useQuery<WeatherMarker[]>(enabled.weather ? `/api/v1/geo-map/weather${query}` : null);
  const inventory = useQuery<InventoryMarker[]>(staff && enabled.inventory ? `/api/v1/geo-map/inventory${query}` : null);

  const markers = useMemo<MapMarker[]>(() => {
    const next: MapMarker[] = [];
    (victims.data ?? []).forEach((item) => next.push({
      id: `victim-${item.id}`,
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
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.shelters.color,
      kind: "Shelter",
      label: `Shelter ${item.status} · ${item.availableBeds ?? 0} beds free · ${item.district ?? ""}`,
      title: "Shelter",
      detail: `${titleCase(item.status, "Unknown status")}${item.district ? ` in ${item.district}` : ""}. ${item.availableBeds ?? 0} beds are still free.`,
    }));
    (weather.data ?? []).forEach((item) => next.push({
      id: `weather-${item.id}`,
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
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.inventory.color,
      kind: "Inventory",
      label: `${item.resourceName ?? "Resource"} · ${item.availableQuantity ?? 0} available`,
      title: item.resourceName?.trim() || "Inventory",
      detail: `${titleCase(item.resourceType, "Resource")}${item.district ? ` in ${item.district}` : ""}. ${item.availableQuantity ?? 0} units are available.`,
    }));
    return next;
  }, [victims.data, zones.data, disasters.data, shelters.data, weather.data, inventory.data]);

  const visibleLayers = staff ? layers : publicLayers;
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
    <div className="relative h-[calc(100dvh-4rem)] w-full">
      <h1 className="sr-only">Operations map</h1>
      <LeafletMap
        markers={markers}
        className="h-full"
        legend={legendItems(visibleLayers, enabled)}
        onToggleLayer={(id) => setEnabled((current) => ({ ...current, [id]: !current[id as MapLayerId] }))}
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
  );
}
