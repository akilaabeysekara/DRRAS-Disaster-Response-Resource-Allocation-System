import { useMemo, useState } from "react";
import LeafletMap, { type MapMarker } from "../components/map/LeafletMap";
import { Field, inputClass, Panel } from "../components/ui/FormBits";
import { useAnnounce } from "../lib/alerts";
import { useAuth } from "../context/AuthContext";
import { isStaff } from "../lib/roles";
import { useQuery } from "../lib/useQuery";

type VictimMarker = { id: string; latitude: number; longitude: number; emergencyType: string; priorityLevel?: string; status: string; numberOfPeople: number };
type ZoneMarker = { id: string; zoneName: string; latitude: number; longitude: number; boundaryGeoJson?: string; effectiveRiskLevel?: string };
type DisasterMarker = { id: string; disasterType: string; status: string; latitude: number; longitude: number; severity?: string };
type ShelterMarker = { id: string; latitude: number; longitude: number; status: string; availableBeds?: number; district?: string };
type WeatherMarker = { id: string; latitude: number; longitude: number; temperature: number; rainfall: number; windSpeed: number };

const publicLayers = ["disasters", "zones", "shelters", "weather"] as const;
const staffLayers = ["victims"] as const;
const layers = [...publicLayers, ...staffLayers] as const;
type Layer = (typeof layers)[number];

const layerStyle: Record<Layer, { label: string; color: string }> = {
  disasters: { label: "Disasters", color: "#dc2626" },
  victims: { label: "Requests", color: "#ec4899" },
  zones: { label: "Zones", color: "#eab308" },
  weather: { label: "Weather", color: "#2563eb" },
  shelters: { label: "Shelters", color: "#059669" },
};

function phrase(value: string | undefined, fallback: string): string {
  if (!value?.trim()) {
    return fallback;
  }
  return value.toLowerCase().replaceAll("_", " ");
}

function titleCase(value: string | undefined, fallback: string): string {
  const text = phrase(value, fallback);
  return text.charAt(0).toUpperCase() + text.slice(1);
}

export default function MapPage() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const [enabled, setEnabled] = useState<Record<Layer, boolean>>({
    victims: true,
    zones: true,
    disasters: true,
    shelters: true,
    weather: true,
  });
  const [latitude, setLatitude] = useState("");
  const [longitude, setLongitude] = useState("");
  const [radiusKm, setRadiusKm] = useState("");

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

  const markers = useMemo<MapMarker[]>(() => {
    const next: MapMarker[] = [];
    (victims.data ?? []).forEach((item) => next.push({
      id: `victim-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: layerStyle.victims.color,
      label: `Request ${item.emergencyType} · ${item.status} · ${item.priorityLevel ?? "unscored"} · ${item.numberOfPeople} people`,
      title: `${titleCase(item.emergencyType, "Emergency")} request`,
      detail: `Open request, currently ${phrase(item.status, "unspecified")}. Priority ${phrase(item.priorityLevel, "not set")}. ${item.numberOfPeople} ${item.numberOfPeople === 1 ? "person needs" : "people need"} help at this point.`,
    }));
    (zones.data ?? []).forEach((item) => next.push({
      id: `zone-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: layerStyle.zones.color,
      label: `${item.zoneName} · risk ${item.effectiveRiskLevel ?? "UNASSESSED"}`,
      title: item.zoneName,
      detail: `Disaster zone. Current risk is ${phrase(item.effectiveRiskLevel, "unassessed")}. The yellow shape is the zone boundary.`,
      polygon: item.boundaryGeoJson,
    }));
    (disasters.data ?? []).forEach((item) => next.push({
      id: `disaster-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: layerStyle.disasters.color,
      label: `${item.disasterType} · ${item.status} · ${item.severity ?? "severity not set"}`,
      title: `${titleCase(item.disasterType, "Disaster")} disaster`,
      detail: `Status ${phrase(item.status, "unknown")}, severity ${phrase(item.severity, "not set")}. This pin is the disaster event.`,
    }));
    (shelters.data ?? []).forEach((item) => next.push({
      id: `shelter-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: layerStyle.shelters.color,
      label: `Shelter ${item.status} · ${item.availableBeds ?? 0} beds free · ${item.district ?? ""}`,
      title: "Shelter",
      detail: `${titleCase(item.status, "Unknown status")}${item.district ? ` in ${item.district}` : ""}. ${item.availableBeds ?? 0} beds are still free.`,
    }));
    (weather.data ?? []).forEach((item) => next.push({
      id: `weather-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: layerStyle.weather.color,
      label: `${item.temperature}°C · rain ${item.rainfall} · wind ${item.windSpeed}`,
      title: "Weather reading",
      detail: `${item.temperature}°C, rainfall ${item.rainfall}, wind ${item.windSpeed}. This is the latest observation at this place.`,
    }));
    return next;
  }, [victims.data, zones.data, disasters.data, shelters.data, weather.data]);

  const visibleLayers = staff ? layers : publicLayers.filter((layer) => layer !== "weather");
  const queries = staff
    ? [victims, zones, disasters, shelters, weather]
    : [zones, disasters, shelters, weather];
  const loading = queries.some((item) => item.loading);
  const error = queries.find((item) => item.error)?.error ?? "";
  useAnnounce(error);

  return (
    <div className="space-y-6">
      <Panel title="Operations map">
        <p className="text-sm text-slate-500">
          Each colour is a different layer, and each pin uses its own place. Click a pin to read what it is. Finished disasters, closed shelters, and completed requests stay off this map. Request locations stay with officers and administrators.
        </p>
        <div className="flex flex-wrap gap-3 text-sm">
          {visibleLayers.map((layer) => (
            <label key={layer} className="inline-flex h-10 items-center gap-2 rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-700 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200">
              <input
                type="checkbox"
                className="h-4 w-4 accent-sky-700"
                checked={enabled[layer]}
                onChange={() => setEnabled((current) => ({ ...current, [layer]: !current[layer] }))}
              />
              <span className="h-3 w-3 rounded-full border border-white shadow-sm" style={{ backgroundColor: layerStyle[layer].color }} />
              {layerStyle[layer].label}
            </label>
          ))}
        </div>
        {staff && (
          <>
            <div className="grid gap-3 md:grid-cols-3">
              <Field label="Latitude">
                <input className={inputClass} value={latitude} onChange={(event) => setLatitude(event.target.value)} />
              </Field>
              <Field label="Longitude">
                <input className={inputClass} value={longitude} onChange={(event) => setLongitude(event.target.value)} />
              </Field>
              <Field label="Radius km">
                <input className={inputClass} value={radiusKm} onChange={(event) => setRadiusKm(event.target.value)} />
              </Field>
            </div>
            <p className="text-xs text-slate-500">Leave the radius blank to load Sri Lanka. A radius limits the layers to that area.</p>
          </>
        )}
        {loading && <p className="text-sm text-slate-500">Loading map layers…</p>}
        {error && <p className="text-sm text-red-600">{error}</p>}
        {!loading && !error && markers.length === 0 && (
          <p className="text-sm text-slate-500">No ongoing records match the selected layers.</p>
        )}
        <LeafletMap markers={markers} className="h-[min(32rem,70vh)] min-h-80 border border-slate-200 dark:border-slate-700" />
      </Panel>
    </div>
  );
}
