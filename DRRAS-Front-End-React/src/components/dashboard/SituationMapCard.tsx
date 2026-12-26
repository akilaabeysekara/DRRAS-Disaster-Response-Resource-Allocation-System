import { Link } from "react-router-dom";
import { MapPinned } from "lucide-react";
import { useMemo, useState } from "react";
import LeafletMap, { type MapMarker } from "../map/LeafletMap";
import { legendItems, mapLayerStyle, sriLankaBoundsQuery, type MapLayerId } from "../map/mapLayers";
import { useAnnounce } from "../../lib/alerts";
import { rowsOf } from "../../lib/records";
import { useQuery } from "../../lib/useQuery";

type DisasterMarker = { id: string; disasterType: string; status: string; latitude: number; longitude: number };
type ZoneMarker = { id: string; zoneName: string; latitude: number; longitude: number; boundaryGeoJson?: string; effectiveRiskLevel?: string };
type ShelterMarker = { id: string; latitude: number; longitude: number; status: string; availableBeds?: number; district?: string };
type WeatherMarker = { id: string; latitude: number; longitude: number; temperature: number; rainfall: number; windSpeed: number };

const homeLayers = ["disasters", "zones", "shelters", "weather"] as const;

function SituationMapCard() {
  const [enabled, setEnabled] = useState<Record<string, boolean>>({
    disasters: true,
    zones: true,
    shelters: true,
    weather: true,
  });
  const disasters = useQuery<DisasterMarker[]>(enabled.disasters ? `/api/v1/geo-map/disasters${sriLankaBoundsQuery}` : null);
  const zones = useQuery<ZoneMarker[]>(enabled.zones ? `/api/v1/geo-map/zones${sriLankaBoundsQuery}` : null);
  const shelters = useQuery<ShelterMarker[]>(enabled.shelters ? `/api/v1/geo-map/shelters${sriLankaBoundsQuery}` : null);
  const weather = useQuery<WeatherMarker[]>(enabled.weather ? `/api/v1/geo-map/weather${sriLankaBoundsQuery}` : null);
  const markers = useMemo<MapMarker[]>(() => {
    const next: MapMarker[] = [];
    rowsOf(disasters.data).forEach((item) => next.push({
      id: `disaster-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.disasters.color,
      kind: "Disaster",
      label: `${item.disasterType} · ${item.status}`,
      title: `${item.disasterType} disaster`,
      detail: `Status ${item.status}. This pin is the disaster event.`,
    }));
    rowsOf(zones.data).forEach((item) => next.push({
      id: `zone-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.zones.color,
      kind: "Zone",
      label: `${item.zoneName} · risk ${item.effectiveRiskLevel ?? "UNASSESSED"}`,
      title: item.zoneName,
      detail: `Disaster zone. Current risk is ${item.effectiveRiskLevel ?? "UNASSESSED"}.`,
      polygon: item.boundaryGeoJson,
    }));
    rowsOf(shelters.data).forEach((item) => next.push({
      id: `shelter-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.shelters.color,
      kind: "Shelter",
      label: `Shelter ${item.status} · ${item.availableBeds ?? 0} beds free${item.district ? ` · ${item.district}` : ""}`,
      title: "Shelter",
      detail: `${item.status}${item.district ? ` in ${item.district}` : ""}. ${item.availableBeds ?? 0} beds are still free.`,
    }));
    rowsOf(weather.data).forEach((item) => next.push({
      id: `weather-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.weather.color,
      kind: "Weather",
      label: `${item.temperature}°C · rain ${item.rainfall} · wind ${item.windSpeed}`,
      title: "Weather reading",
      detail: `${item.temperature}°C, rainfall ${item.rainfall}, wind ${item.windSpeed}.`,
    }));
    return next.filter((marker) => Number.isFinite(marker.latitude) && Number.isFinite(marker.longitude));
  }, [disasters.data, zones.data, shelters.data, weather.data]);

  const loading = disasters.loading || zones.loading || shelters.loading || weather.loading;
  const error = disasters.error || zones.error || shelters.error || weather.error;
  useAnnounce(error);

  const status = error
    ? error
    : loading
      ? "Loading map layers…"
      : markers.length === 0
        ? "No ongoing disasters, zones, shelters, or weather observations are located."
        : "";

  return (
    <section className="relative flex h-full min-h-[380px] flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900 xl:min-h-[560px]">
      <div className="shrink-0 px-5 pt-5 sm:px-6 sm:pt-6">
        <div className="flex items-center gap-2.5">
          <span className="text-slate-500 dark:text-slate-400">
            <MapPinned size={17} strokeWidth={2} />
          </span>
          <h2 className="text-sm font-semibold tracking-wide text-slate-700 dark:text-slate-300">
            LIVE SITUATION MAP
          </h2>
        </div>
        <div className="mt-4 border-t border-slate-200 dark:border-slate-700" />
      </div>
      <div className="situation-map relative min-h-[320px] flex-1 xl:min-h-[480px]">
        <LeafletMap
          markers={markers}
          className="absolute inset-0 h-full min-h-[320px] xl:min-h-[480px]"
          legend={legendItems(homeLayers, enabled)}
          onToggleLayer={(id) => setEnabled((current) => ({ ...current, [id]: !current[id as MapLayerId] }))}
          status={status}
          compactLegend
        />
        <Link
          to="/map"
          className="absolute bottom-0 right-20 z-[400] rounded-md bg-white/95 px-2 py-1 text-[11px] font-medium leading-4 text-slate-700 shadow-md ring-1 ring-slate-200/80 dark:bg-slate-900/95 dark:text-slate-200 dark:ring-slate-700 xl:right-0"
        >
          Open full map
        </Link>
      </div>
    </section>
  );
}

export default SituationMapCard;
