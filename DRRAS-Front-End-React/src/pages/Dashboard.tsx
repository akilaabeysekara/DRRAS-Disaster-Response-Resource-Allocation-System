import { Link } from "react-router-dom";
import WeatherCard from "../components/dashboard/WeatherCard";
import SituationMapCard from "../components/dashboard/SituationMapCard";
import RecentAlertsCard from "../components/dashboard/RecentAlertsCard";
import DisasterLocationsCard from "../components/dashboard/DisasterLocationsCard";
import RescueUpdatesCard from "../components/dashboard/RescueUpdatesCard";
import ShelterSnapshot from "../components/dashboard/ShelterSnapshot";
import OperationsSummary from "../components/dashboard/OperationsSummary";
import { useAuth } from "../context/AuthContext";
import { isAdmin, isStaff } from "../lib/roles";
import { buttonClass, PageHeader, quietButtonClass } from "../components/ui/FormBits";

function Dashboard() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const admin = isAdmin(session?.role);

  return (
    <div className="space-y-6">
      <PageHeader
        eyebrow="Situation"
        title={admin ? "Administration" : staff ? "Operations" : "Public situation"}
        description={admin
          ? "System accounts sit beside the operational picture. Deleting records stays an administrator action."
          : staff
            ? "Open requests, missions, stock, risk, and aid for this officer account."
            : "Published alerts, disasters, shelters, and weather. Request help without an account."}
      />
        {!session && (
          <p className="text-sm text-slate-600 dark:text-slate-300">
            <Link className="font-medium text-emerald-700 dark:text-emerald-400" to="/login">Sign in</Link>
            {" "}to record a donation or use decision support. Rescue, inventory, and accounts stay with authorized roles.
          </p>
        )}
        {session?.role === "PUBLIC" && (
          <p className="text-sm text-slate-500">
            This public account can register requests and record donations. It cannot assign rescue teams, move stock, or manage users.
          </p>
        )}

      {staff && <OperationsSummary />}

      <section className="grid gap-6 xl:grid-cols-12">
        <div className="xl:col-span-3"><WeatherCard /></div>
        <div className="min-h-[360px] xl:col-span-6"><SituationMapCard /></div>
        <div className="xl:col-span-3"><RecentAlertsCard /></div>
        <div className="xl:col-span-3"><DisasterLocationsCard /></div>
        {staff ? (
          <>
            <div className="xl:col-span-3"><RescueUpdatesCard /></div>
            <div className="xl:col-span-6"><ShelterSnapshot /></div>
          </>
        ) : (
          <div className="xl:col-span-9 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900 sm:p-6">
            <h2 className="text-lg font-semibold tracking-tight">What you can do now</h2>
            <div className="mt-4 flex flex-wrap gap-2">
              <Link className={buttonClass} to="/victim-requests">Register a request</Link>
              <Link className={quietButtonClass} to="/alerts">Read alerts</Link>
              <Link className={quietButtonClass} to="/donations">View donations</Link>
              <Link className={quietButtonClass} to="/damage">View damage reports</Link>
            </div>
          </div>
        )}
      </section>
    </div>
  );
}

export default Dashboard;
