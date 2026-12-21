import { Ambulance } from "lucide-react";
import { Link } from "react-router-dom";
import DashboardCard from "./DashboardCard";
import { AsyncNotice } from "../ui/FormBits";
import { useAuth } from "../../context/AuthContext";
import { rowsOf } from "../../lib/records";
import { isStaff } from "../../lib/roles";
import { useQuery } from "../../lib/useQuery";

type Update = { id: string; message: string; rescueMissionId: string; createdAt?: string };

function RescueUpdatesCard() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const query = useQuery<Update[]>(staff ? "/api/v1/rescue-updates" : null);
  const updates = rowsOf(query.data);

  return (
    <DashboardCard title="RESCUE UPDATES" icon={<Ambulance size={17} strokeWidth={2} />}>
      <div className="h-full max-h-[265px] min-h-0 overflow-y-auto pr-1">
        {!staff && (
          <p className="text-sm text-slate-500">
            Rescue updates are visible to officers. <Link className="text-emerald-700" to="/login">Sign in</Link>
          </p>
        )}
        {staff && (
          <AsyncNotice loading={query.loading} error={query.error} empty={updates.length === 0} emptyText="No rescue updates are recorded." onRetry={query.reload}>
            {updates.map((update) => (
              <div key={update.id} className="border-b border-slate-200 py-3 first:pt-0 last:border-0 dark:border-slate-800">
                <p className="text-xs text-slate-700 dark:text-slate-300">
                  <Ambulance size={15} strokeWidth={2} className="mr-1.5 inline text-red-500" />
                  {update.message}
                </p>
                <p className="mt-1 text-xs text-slate-500">{update.createdAt ?? update.rescueMissionId}</p>
              </div>
            ))}
          </AsyncNotice>
        )}
      </div>
    </DashboardCard>
  );
}

export default RescueUpdatesCard;
