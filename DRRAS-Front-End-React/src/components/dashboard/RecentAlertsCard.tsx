import { Bell, Siren } from "lucide-react";
import DashboardCard from "./DashboardCard";
import { AsyncNotice } from "../ui/FormBits";
import { rowsOf } from "../../lib/records";
import { useQuery } from "../../lib/useQuery";
import { urgentFirst } from "../../lib/urgency";

type Alert = { id: string; title: string; message: string; severity: string; active: boolean };

function RecentAlertsCard() {
  const query = useQuery<Alert[]>("/api/v1/alerts/active");
  const alerts = urgentFirst(rowsOf(query.data));

  return (
    <DashboardCard title="RECENT ALERTS" icon={<Bell size={17} strokeWidth={2} />}>
      <div className="h-full max-h-[265px] min-h-0 overflow-y-auto pr-1">
        <AsyncNotice loading={query.loading} error={query.error} empty={alerts.length === 0} emptyText="No active alerts." onRetry={query.reload}>
          {alerts.map((alert) => (
            <div key={alert.id} className="border-b border-slate-200 py-3 first:pt-0 last:border-0 dark:border-slate-800">
              <p className="text-xs leading-5 text-slate-700 dark:text-slate-300">
                <Siren size={15} strokeWidth={2} className="mr-1.5 inline text-red-500" />
                {alert.title}
              </p>
              <p className="mt-1 text-xs text-slate-500">{alert.severity} · {alert.message}</p>
            </div>
          ))}
        </AsyncNotice>
      </div>
    </DashboardCard>
  );
}

export default RecentAlertsCard;
