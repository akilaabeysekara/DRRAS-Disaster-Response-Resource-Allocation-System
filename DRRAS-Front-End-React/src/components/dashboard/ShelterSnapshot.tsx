import { House } from "lucide-react";
import { Link } from "react-router-dom";
import DashboardCard from "./DashboardCard";
import { AsyncNotice } from "../ui/FormBits";
import { rowsOf } from "../../lib/records";
import { urgentFirst } from "../../lib/urgency";
import { useQuery } from "../../lib/useQuery";

type Shelter = {
  id: string;
  name: string;
  status?: string;
  capacity?: number;
  currentOccupancy?: number;
  availableCapacity?: number;
  district?: string;
};

export default function ShelterSnapshot() {
  const query = useQuery<Shelter[]>("/api/v1/shelters");
  const shelters = urgentFirst(rowsOf(query.data).filter((shelter) => shelter.status !== "CLOSED"));

  return (
    <DashboardCard title="SHELTER SPACE" icon={<House size={17} strokeWidth={2} />}>
      <div className="h-full max-h-[265px] min-h-0 overflow-y-auto pr-1">
        <AsyncNotice
          loading={query.loading}
          error={query.error}
          empty={shelters.length === 0}
          emptyText="No open shelters are published."
          onRetry={query.reload}
        >
          {shelters.map((shelter) => (
            <div key={shelter.id} className="border-b border-slate-200 py-3 first:pt-0 last:border-0 dark:border-slate-800">
              <p className="text-sm font-medium text-slate-700 dark:text-slate-200">
                <House size={15} strokeWidth={2} className="mr-1.5 inline text-sky-500" />
                {shelter.name}
              </p>
              <p className="text-xs text-slate-500">
                {shelter.status ?? "status not set"}
                {" · "}
                {shelter.availableCapacity ?? "capacity not published"} free
                {shelter.district ? ` · ${shelter.district}` : ""}
              </p>
            </div>
          ))}
        </AsyncNotice>
        <Link to="/operations?tab=shelters" className="mt-3 inline-block text-sm font-medium text-emerald-700">Open shelter operations</Link>
      </div>
    </DashboardCard>
  );
}
