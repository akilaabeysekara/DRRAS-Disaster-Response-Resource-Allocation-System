import { MapPin } from "lucide-react";
import DashboardCard from "./DashboardCard";
import { AsyncNotice } from "../ui/FormBits";
import { useQuery } from "../../lib/useQuery";

type Disaster = { id: string; disasterType: string; description: string; status?: string };

function DisasterLocationsCard() {
  const query = useQuery<Disaster[]>("/api/v1/disaster-events/active");

  return (
    <DashboardCard title="ACTIVE DISASTERS" icon={<MapPin size={17} strokeWidth={2} />}>
      <div className="h-full max-h-[265px] min-h-0 overflow-y-auto pr-1">
        <AsyncNotice loading={query.loading} error={query.error} empty={(query.data ?? []).length === 0} emptyText="No active disasters." onRetry={query.reload}>
          {(query.data ?? []).map((disaster) => (
            <div key={disaster.id} className="border-b border-slate-200 py-3 first:pt-0 last:border-0 dark:border-slate-800">
              <p className="text-sm font-medium text-slate-700 dark:text-slate-200">{disaster.disasterType}</p>
              <p className="text-xs text-slate-500">{disaster.status ?? "ACTIVE"} · {disaster.description}</p>
            </div>
          ))}
        </AsyncNotice>
      </div>
    </DashboardCard>
  );
}

export default DisasterLocationsCard;
