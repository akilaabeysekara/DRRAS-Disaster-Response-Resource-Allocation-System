import { Link } from "react-router-dom";
import WeatherCard from "../components/dashboard/WeatherCard";
import SituationMapCard from "../components/dashboard/SituationMapCard";
import RecentAlertsCard from "../components/dashboard/RecentAlertsCard";
import DisasterLocationsCard from "../components/dashboard/DisasterLocationsCard";
import RescueUpdatesCard from "../components/dashboard/RescueUpdatesCard";
import ShelterSnapshot from "../components/dashboard/ShelterSnapshot";
import OperationsSummary from "../components/dashboard/OperationsSummary";
import RoleDesk from "../components/dashboard/RoleDesk";
import { useAuth } from "../context/AuthContext";
import { isStaff } from "../lib/roles";
import { ErrorBoundary } from "../components/ui/ErrorBoundary";

function Dashboard() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);

  return (
    <div>
      {!session && (
        <p className="-mt-6 mb-1 text-sm text-slate-600 dark:text-slate-300 lg:-mt-8">
          <Link className="font-semibold text-red-600 dark:text-red-400" to="/victim-requests">Request Help</Link>
          {" "}works with a sign-in or without one. Send your name, phone number, and location now.
        </p>
      )}

      <div className="space-y-6">
        {staff && <ErrorBoundary><RoleDesk /></ErrorBoundary>}
        {staff && <ErrorBoundary><OperationsSummary /></ErrorBoundary>}

        <section className="grid gap-6 xl:grid-cols-12">
          <div className="xl:col-span-3"><ErrorBoundary><WeatherCard /></ErrorBoundary></div>
          <div className="min-h-[380px] xl:col-span-6 xl:min-h-[560px]"><ErrorBoundary><SituationMapCard /></ErrorBoundary></div>
          <div className="xl:col-span-3"><ErrorBoundary><RecentAlertsCard /></ErrorBoundary></div>
          <div className={staff ? "xl:col-span-3" : "xl:col-span-6"}><ErrorBoundary><DisasterLocationsCard /></ErrorBoundary></div>
          {staff && <div className="xl:col-span-3"><ErrorBoundary><RescueUpdatesCard /></ErrorBoundary></div>}
          <div className="xl:col-span-6"><ErrorBoundary><ShelterSnapshot /></ErrorBoundary></div>
        </section>
      </div>
    </div>
  );
}

export default Dashboard;
