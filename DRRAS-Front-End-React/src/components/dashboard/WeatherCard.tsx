import { CloudSun, Droplets, Thermometer, Wind } from "lucide-react";
import type { ReactNode } from "react";
import DashboardCard from "./DashboardCard";
import { AsyncNotice } from "../ui/FormBits";
import { useQuery } from "../../lib/useQuery";

type Weather = {
  id: string;
  temperature: number;
  rainfall: number;
  windSpeed: number;
  humidity: number;
  recordedAt: string;
};

function WeatherCard() {
  const query = useQuery<Weather[]>("/api/v1/weather-data");
  const latest = [...(query.data ?? [])].sort((left, right) => right.recordedAt.localeCompare(left.recordedAt))[0];

  return (
    <DashboardCard title="WEATHER DATA" icon={<CloudSun size={17} strokeWidth={2} />}>
        <AsyncNotice loading={query.loading} error={query.error} empty={!latest} emptyText="No weather observations are recorded." onRetry={query.reload}>
        {latest && (
          <div className="space-y-4 text-sm">
            <Row icon={<Thermometer size={15} className="text-red-400" />} label="Temperature" value={`${latest.temperature}°C`} />
            <Row icon={<Droplets size={15} className="text-sky-400" />} label="Rainfall" value={String(latest.rainfall)} />
            <Row icon={<Wind size={15} className="text-slate-400" />} label="Wind" value={String(latest.windSpeed)} />
            <Row icon={<CloudSun size={15} className="text-sky-400" />} label="Humidity" value={String(latest.humidity)} />
            <p className="text-xs text-slate-500">Recorded {latest.recordedAt}</p>
          </div>
        )}
      </AsyncNotice>
    </DashboardCard>
  );
}

function Row({ icon, label, value }: { icon: ReactNode; label: string; value: string }) {
  return (
    <div className="flex items-center justify-between gap-3">
      <div className="flex items-center gap-2 text-slate-500 dark:text-slate-400">{icon}<span>{label}</span></div>
      <span className="font-semibold text-slate-700 dark:text-slate-200">{value}</span>
    </div>
  );
}

export default WeatherCard;
