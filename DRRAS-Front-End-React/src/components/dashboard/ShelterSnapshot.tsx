import { House } from "lucide-react";
import { Link } from "react-router-dom";
import DashboardCard from "./DashboardCard";
import { AsyncNotice } from "../ui/FormBits";
import { useAuth } from "../../context/AuthContext";
import { rowsOf } from "../../lib/records";
import { isStaff } from "../../lib/roles";
import { urgentFirst } from "../../lib/urgency";
import { useQuery } from "../../lib/useQuery";
import { ToneBadge } from "../ui/ToneBadge";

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
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const query = useQuery<Shelter[]>("/api/v1/shelters");
  const shelters = urgentFirst(rowsOf(query.data).filter((shelter) => shelter.status !== "CLOSED"));

  return (
    <DashboardCard title="SHELTER SPACE" icon={<House size={17} strokeWidth={2} />}>
      <div className="@container flex h-full min-h-0 flex-col">
        <div className="min-h-0 flex-1 overflow-y-auto pr-1">
          <AsyncNotice
            loading={query.loading}
            error={query.error}
            empty={shelters.length === 0}
            emptyText="No open shelters are published."
            onRetry={query.reload}
          >
            <div className="grid gap-x-6 @lg:grid-cols-2">
              {shelters.map((shelter) => (
                <div key={shelter.id} className="border-b border-slate-200 py-3 first:pt-0 last:border-0 dark:border-slate-800 @lg:[&:nth-last-child(-n+2)]:border-0">
                  <p className="text-sm font-medium text-slate-700 dark:text-slate-200">
                    <House size={15} strokeWidth={2} className="mr-1.5 inline text-sky-500" />
                    {shelter.name}
                  </p>
                  <p className="mt-1 flex flex-wrap items-center gap-1.5 text-xs text-slate-500">
                    <ToneBadge value={shelter.status ?? "status not set"} column="Status" />
                    <span>
                      {shelter.availableCapacity ?? "capacity not published"} free
                      {shelter.district ? ` · ${shelter.district}` : ""}
                    </span>
                  </p>
                </div>
              ))}
            </div>
          </AsyncNotice>
        </div>
        <Link to="/operations?tab=shelters" className="mt-3 inline-block shrink-0 text-sm font-medium text-sky-700 dark:text-sky-300">
          {staff ? "Open shelter operations" : "Find Shelter"}
        </Link>
      </div>
    </DashboardCard>
  );
}
