import { Link } from "react-router-dom";
import { MapPinned } from "lucide-react";
import { useMemo } from "react";
import DashboardCard from "./DashboardCard";
import LeafletMap, { type MapMarker } from "../map/LeafletMap";
import { useAuth } from "../../context/AuthContext";
import { isStaff } from "../../lib/roles";
import { useQuery } from "../../lib/useQuery";

type DisasterMarker = { id: string; disasterType: string; status: string; latitude: number; longitude: number };
type ShelterMarker = { id: string; status: string; latitude: number; longitude: number; availableBeds?: number };

function SituationMapCard() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const area = "?minLatitude=5.9&maxLatitude=9.9&minLongitude=79.6&maxLongitude=81.9";
  const disasters = useQuery<DisasterMarker[]>(staff ? `/api/v1/geo-map/disasters${area}` : null);
  const shelters = useQuery<ShelterMarker[]>(staff ? `/api/v1/geo-map/shelters${area}` : null);
  const markers = useMemo<MapMarker[]>(() => {
    const next: MapMarker[] = [];
    (disasters.data ?? []).forEach((item) => next.push({
      id: item.id,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#7c3aed",
      label: `${item.disasterType} · ${item.status}`,
    }));
    (shelters.data ?? []).forEach((item) => next.push({
      id: item.id,
      latitude: item.latitude,
      longitude: item.longitude,
      color: "#059669",
      label: `Shelter ${item.status} · ${item.availableBeds ?? 0} beds free`,
    }));
    return next;
  }, [disasters.data, shelters.data]);

  return (
    <DashboardCard title="LIVE SITUATION MAP" icon={<MapPinned size={17} strokeWidth={2} />}>
      <div className="flex h-full min-h-[320px] flex-col gap-3">
        {!staff && (
          <p className="text-sm text-slate-500">
            The live map of disasters, victims, shelters, inventory, and weather is available after an officer signs in.
          </p>
        )}
        {staff && (disasters.error || shelters.error) && (
          <p className="text-sm text-red-600">{disasters.error || shelters.error}</p>
        )}
        {staff && (disasters.loading || shelters.loading) && <p className="text-sm text-slate-500">Loading map layers…</p>}
        <LeafletMap markers={staff ? markers : []} className="min-h-[300px] flex-1" />
        <Link to="/map" className="text-sm font-medium text-emerald-700">Open the full map</Link>
      </div>
    </DashboardCard>
  );
}

export default SituationMapCard;
