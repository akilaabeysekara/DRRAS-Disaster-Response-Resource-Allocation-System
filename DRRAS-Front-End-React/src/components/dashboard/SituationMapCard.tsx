import { Link } from "react-router-dom";
import { MapPinned } from "lucide-react";
import { useMemo } from "react";
import DashboardCard from "./DashboardCard";
import LeafletMap, { type MapMarker } from "../map/LeafletMap";
import { useAnnounce } from "../../lib/alerts";
import { rowsOf } from "../../lib/records";
import { useQuery } from "../../lib/useQuery";

type DisasterMarker = { id: string; disasterType: string; status: string; latitude: number; longitude: number };
type ZoneMarker = { id: string; zoneName: string; latitude: number; longitude: number; boundaryGeoJson?: string; effectiveRiskLevel?: string };
type ShelterMarker = { id: string; latitude: number; longitude: number; status: string; availableBeds?: number; district?: string };
type WeatherMarker = { id: string; latitude: number; longitude: number; temperature: number; rainfall: number; windSpeed: number };

const area = "?minLatitude=5.9&maxLatitude=9.9&minLongitude=79.6&maxLongitude=81.9";

function SituationMapCard() {
  const disasters = useQuery<DisasterMarker[]>(`/api/v1/geo-map/disasters${area}`);
  const zones = useQuery<ZoneMarker[]>(`/api/v1/geo-map/zones${area}`);
  const shelters = useQuery<ShelterMarker[]>(`/api/v1/geo-map/shelters${area}`);
  const weather = useQuery<WeatherMarker[]>(`/api/v1/geo-map/weather${area}`);
  const markers = useMemo<MapMarker[]>(() => {
    const next: MapMarker[] = [];
    rowsOf(disasters.data).forEach((item) => next.push({
      id: `disaster-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#dc2626",
      label: `${item.disasterType} · ${item.status}`,
      title: `${item.disasterType} disaster`,
      detail: `Status ${item.status}. This pin is the disaster event.`,
    }));
    rowsOf(zones.data).forEach((item) => next.push({
      id: `zone-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#eab308",
      label: `${item.zoneName} · risk ${item.effectiveRiskLevel ?? "UNASSESSED"}`,
      title: item.zoneName,
      detail: `Disaster zone. Current risk is ${item.effectiveRiskLevel ?? "UNASSESSED"}.`,
      polygon: item.boundaryGeoJson,
    }));
    rowsOf(shelters.data).forEach((item) => next.push({
      id: `shelter-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#059669",
      label: `Shelter ${item.status} · ${item.availableBeds ?? 0} beds free${item.district ? ` · ${item.district}` : ""}`,
      title: "Shelter",
      detail: `${item.status}${item.district ? ` in ${item.district}` : ""}. ${item.availableBeds ?? 0} beds are still free.`,
    }));
    rowsOf(weather.data).forEach((item) => next.push({
      id: `weather-${item.id}`,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#2563eb",
      label: `${item.temperature}°C · rain ${item.rainfall} · wind ${item.windSpeed}`,
      title: "Weather reading",
      detail: `${item.temperature}°C, rainfall ${item.rainfall}, wind ${item.windSpeed}.`,
    }));
    return next.filter((marker) => Number.isFinite(marker.latitude) && Number.isFinite(marker.longitude));
  }, [disasters.data, zones.data, shelters.data, weather.data]);

  const loading = disasters.loading || zones.loading || shelters.loading || weather.loading;
  const error = disasters.error || zones.error || shelters.error || weather.error;
  useAnnounce(error);

  return (
    <DashboardCard title="LIVE SITUATION MAP" icon={<MapPinned size={17} strokeWidth={2} />}>
      <div className="flex h-full min-h-[320px] flex-col gap-3">
        <p className="text-xs text-slate-500">
          Active disasters, their zones, shelters that are still operating, and the latest weather. Finished records stay off this map.
        </p>
        {error && <p className="text-sm text-red-600">{error}</p>}
        {loading && <p className="text-sm text-slate-500">Loading map layers…</p>}
        {!loading && !error && markers.length === 0 && (
          <p className="text-sm text-slate-500">No ongoing disasters, zones, shelters, or weather observations are located.</p>
        )}
        <LeafletMap markers={markers} className="min-h-[300px] flex-1" />
        <Link to="/map" className="text-sm font-medium text-emerald-700">Open the full map</Link>
      </div>
    </DashboardCard>
  );
}

export default SituationMapCard;
