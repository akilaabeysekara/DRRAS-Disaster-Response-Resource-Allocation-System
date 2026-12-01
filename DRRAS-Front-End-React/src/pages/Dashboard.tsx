
import WeatherCard from "../components/dashboard/WeatherCard";
import SituationMapCard from "../components/dashboard/SituationMapCard";
import RecentAlertsCard from "../components/dashboard/RecentAlertsCard";
import DisasterLocationsCard from "../components/dashboard/DisasterLocationsCard";
import RescueUpdatesCard from "../components/dashboard/RescueUpdatesCard";

function Dashboard() {
  return (
    <div className="w-full">

      {/* ========================= */}
      {/* DASHBOARD CONTENT */}
      {/* ========================= */}

      <section
        className="
          grid
          gap-6

          xl:grid-cols-12
          xl:grid-rows-[minmax(0,1fr)_minmax(0,1fr)]

          xl:min-h-[720px]
        "
      >

        {/* ========================= */}
        {/* LEFT COLUMN - WEATHER */}
        {/* ========================= */}

        <div
          className="
            min-h-0
            xl:col-span-3
            xl:col-start-1
            xl:row-start-1
          "
        >
          <WeatherCard />
        </div>

        {/* ========================= */}
        {/* CENTER - SITUATION MAP */}
        {/* ========================= */}

        <div
          className="
            min-h-0
            xl:col-span-6
            xl:col-start-4
            xl:row-span-2
            xl:row-start-1
          "
        >
          <SituationMapCard />
        </div>

        {/* ========================= */}
        {/* RIGHT COLUMN - ALERTS */}
        {/* ========================= */}

        <div
          className="
            min-h-0
            xl:col-span-3
            xl:col-start-10
            xl:row-start-1
          "
        >
          <RecentAlertsCard />
        </div>

        {/* ========================= */}
        {/* LEFT COLUMN - LOCATIONS */}
        {/* ========================= */}

        <div
          className="
            min-h-0
            xl:col-span-3
            xl:col-start-1
            xl:row-start-2
          "
        >
          <DisasterLocationsCard />
        </div>

        {/* ========================= */}
        {/* RIGHT COLUMN - RESCUE */}
        {/* ========================= */}

        <div
          className="
            min-h-0
            xl:col-span-3
            xl:col-start-10
            xl:row-start-2
          "
        >
          <RescueUpdatesCard />
        </div>

      </section>
    </div>
  );
}

export default Dashboard;