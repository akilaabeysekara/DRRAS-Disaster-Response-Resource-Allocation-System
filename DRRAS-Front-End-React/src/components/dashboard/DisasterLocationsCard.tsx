import {
  AudioWaveform,
  CloudLightning,
  Flame,
  MapPin,
  Mountain,
  TriangleAlert,
  Waves,
  WavesArrowUp,
  type LucideIcon,
} from "lucide-react";
import DashboardCard from "./DashboardCard";
import { AsyncNotice } from "../ui/FormBits";
import { rowsOf } from "../../lib/records";
import { useQuery } from "../../lib/useQuery";
import { urgentFirst } from "../../lib/urgency";
import { ToneBadge } from "../ui/ToneBadge";

type Disaster = { id: string; disasterType: string; description: string; status?: string };

const disasterIcons: Record<string, { icon: LucideIcon; className: string }> = {
  FLOOD: { icon: Waves, className: "text-sky-600" },
  LANDSLIDE: { icon: Mountain, className: "text-amber-700" },
  EARTHQUAKE: { icon: AudioWaveform, className: "text-orange-700" },
  FIRE: { icon: Flame, className: "text-orange-500" },
  STORM: { icon: CloudLightning, className: "text-indigo-600" },
  TSUNAMI: { icon: WavesArrowUp, className: "text-blue-700" },
  OTHER: { icon: TriangleAlert, className: "text-slate-500" },
};

function DisasterLocationsCard() {
  const query = useQuery<Disaster[]>("/api/v1/disaster-events/active");
  const disasters = urgentFirst(rowsOf(query.data));

  return (
    <DashboardCard title="ACTIVE DISASTERS" icon={<MapPin size={17} strokeWidth={2} />}>
      <div className="@container h-full min-h-0 overflow-y-auto pr-1">
        <AsyncNotice loading={query.loading} error={query.error} empty={disasters.length === 0} emptyText="No active disasters." onRetry={query.reload}>
          <div className="grid gap-x-6 @lg:grid-cols-2">
            {disasters.map((disaster) => {
              const match = disasterIcons[disaster.disasterType] ?? disasterIcons.OTHER;
              const Icon = match.icon;
              return (
                <div key={disaster.id} className="border-b border-slate-200 py-3 first:pt-0 last:border-0 dark:border-slate-800 @lg:[&:nth-last-child(-n+2)]:border-0">
                  <p className="flex items-center gap-1.5 text-sm font-medium text-slate-700 dark:text-slate-200">
                    <Icon size={15} strokeWidth={2} className={`shrink-0 ${match.className}`} aria-hidden="true" />
                    {disaster.disasterType}
                  </p>
                  <p className="mt-1 flex flex-wrap items-center gap-1.5 text-xs text-slate-500">
                    <ToneBadge value={disaster.status ?? "ACTIVE"} column="Status" />
                    <span>{disaster.description}</span>
                  </p>
                </div>
              );
            })}
          </div>
        </AsyncNotice>
      </div>
    </DashboardCard>
  );
}

export default DisasterLocationsCard;
