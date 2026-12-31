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
import { PageLayout } from "../layouts/PageLayout";

function Dashboard() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);

  return (
    <PageLayout className="gap-6">
      <section className="grid gap-6 xl:grid-cols-12">
        <div className="xl:col-span-3"><ErrorBoundary><WeatherCard /></ErrorBoundary></div>
        <div className="min-h-[380px] xl:col-span-6 xl:min-h-[560px]"><ErrorBoundary><SituationMapCard /></ErrorBoundary></div>
        <div className="xl:col-span-3"><ErrorBoundary><RecentAlertsCard /></ErrorBoundary></div>
        {!staff && <div className="xl:col-span-6"><ErrorBoundary><DisasterLocationsCard /></ErrorBoundary></div>}
        {!staff && <div className="xl:col-span-6"><ErrorBoundary><ShelterSnapshot /></ErrorBoundary></div>}
      </section>

      {staff && <ErrorBoundary><RoleDesk /></ErrorBoundary>}
      {staff && <ErrorBoundary><OperationsSummary /></ErrorBoundary>}

      {staff && (
        <section className="grid gap-6 xl:grid-cols-12">
          <div className="xl:col-span-3"><ErrorBoundary><DisasterLocationsCard /></ErrorBoundary></div>
          <div className="xl:col-span-3"><ErrorBoundary><RescueUpdatesCard /></ErrorBoundary></div>
          <div className="xl:col-span-6"><ErrorBoundary><ShelterSnapshot /></ErrorBoundary></div>
        </section>
      )}
    </PageLayout>
  );
}

export default Dashboard;
