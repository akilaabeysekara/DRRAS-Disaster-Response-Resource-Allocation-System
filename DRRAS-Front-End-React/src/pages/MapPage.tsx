import { useMemo, useState } from "react";
import { Link } from "react-router-dom";
import LeafletMap, { type MapMarker } from "../components/map/LeafletMap";
import { Field, inputClass, Panel } from "../components/ui/FormBits";
import { useAuth } from "../context/AuthContext";
import { isStaff } from "../lib/roles";
import { useQuery } from "../lib/useQuery";

type VictimMarker = { id: string; latitude: number; longitude: number; emergencyType: string; priorityLevel?: string; status: string; numberOfPeople: number };
type ZoneMarker = { id: string; zoneName: string; latitude: number; longitude: number; boundaryGeoJson?: string; effectiveRiskLevel?: string };
type DisasterMarker = { id: string; disasterType: string; status: string; latitude: number; longitude: number; severity?: string };
type ShelterMarker = { id: string; latitude: number; longitude: number; status: string; availableBeds?: number; district?: string };
type InventoryMarker = { id: string; latitude: number; longitude: number; resourceName: string; availableQuantity: number; district?: string };
type WeatherMarker = { id: string; latitude: number; longitude: number; temperature: number; rainfall: number; windSpeed: number };

const layers = ["victims", "zones", "disasters", "shelters", "inventory", "weather"] as const;
type Layer = (typeof layers)[number];

export default function MapPage() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const [enabled, setEnabled] = useState<Record<Layer, boolean>>({
    victims: true,
    zones: true,
    disasters: true,
    shelters: true,
    inventory: true,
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
  const zones = useQuery<ZoneMarker[]>(staff && enabled.zones ? `/api/v1/geo-map/zones${query}` : null);
  const disasters = useQuery<DisasterMarker[]>(staff && enabled.disasters ? `/api/v1/geo-map/disasters${query}` : null);
  const shelters = useQuery<ShelterMarker[]>(staff && enabled.shelters ? `/api/v1/geo-map/shelters${query}` : null);
  const inventory = useQuery<InventoryMarker[]>(staff && enabled.inventory ? `/api/v1/geo-map/inventory${query}` : null);
  const weather = useQuery<WeatherMarker[]>(staff && enabled.weather ? `/api/v1/geo-map/weather${query}` : null);

  const markers = useMemo<MapMarker[]>(() => {
    const next: MapMarker[] = [];
    (victims.data ?? []).forEach((item) => next.push({
      id: `victim-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#dc2626",
      label: `Request ${item.emergencyType} · ${item.status} · ${item.priorityLevel ?? "unscored"} · ${item.numberOfPeople} people`,
    }));
    (zones.data ?? []).forEach((item) => next.push({
      id: `zone-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#ea580c",
      label: `${item.zoneName} · risk ${item.effectiveRiskLevel ?? "UNASSESSED"}`,
      polygon: item.boundaryGeoJson,
    }));
    (disasters.data ?? []).forEach((item) => next.push({
      id: `disaster-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#7c3aed",
      label: `${item.disasterType} · ${item.status} · ${item.severity ?? "severity not set"}`,
    }));
    (shelters.data ?? []).forEach((item) => next.push({
      id: `shelter-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#059669",
      label: `Shelter ${item.status} · ${item.availableBeds ?? 0} beds free · ${item.district ?? ""}`,
    }));
    (inventory.data ?? []).forEach((item) => next.push({
      id: `inventory-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#2563eb",
      label: `${item.resourceName} · ${item.availableQuantity} available · ${item.district ?? ""}`,
    }));
    (weather.data ?? []).forEach((item) => next.push({
      id: `weather-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#0284c7",
      label: `${item.temperature}°C · rain ${item.rainfall} · wind ${item.windSpeed}`,
    }));
    return next;
  }, [victims.data, zones.data, disasters.data, shelters.data, inventory.data, weather.data]);

  const queries = [victims, zones, disasters, shelters, inventory, weather];
  const loading = staff && queries.some((item) => item.loading);
  const error = queries.find((item) => item.error)?.error ?? "";

  return (
    <div className="space-y-4">
      <Panel title="Operations map">
        {!staff && (
          <p className="text-sm text-slate-500">
            Victim locations, risk zones, shelters, inventory, and weather observations are staff maps.
            <Link className="ml-1 text-emerald-700" to="/login">Sign in</Link>
          </p>
        )}
        {staff && (
          <>
            <div className="flex flex-wrap gap-3 text-sm">
              {layers.map((layer) => (
                <label key={layer} className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={enabled[layer]}
                    onChange={() => setEnabled((current) => ({ ...current, [layer]: !current[layer] }))}
                  />
                  {layer}
                </label>
              ))}
            </div>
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
            <p className="text-xs text-slate-500">Leave the radius blank to load Sri Lanka. A radius limits the layers to that area. Names and phone numbers are not on victim markers.</p>
          </>
        )}
        {loading && <p className="text-sm text-slate-500">Loading map layers…</p>}
        {error && <p className="text-sm text-red-600">{error}</p>}
        {staff && !loading && !error && markers.length === 0 && (
          <p className="text-sm text-slate-500">No located records match the selected layers.</p>
        )}
        <LeafletMap markers={staff ? markers : []} className="h-[560px]" />
      </Panel>
    </div>
  );
}
