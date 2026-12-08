import { CloudSun, Droplets, Thermometer, Wind } from "lucide-react";
import { useEffect, useState, type ReactNode } from "react";
import DashboardCard from "./DashboardCard";
import { AsyncNotice } from "../ui/FormBits";
import { api } from "../../lib/api";
import { rowsOf } from "../../lib/records";
import { useQuery } from "../../lib/useQuery";

type Weather = {
  id: string;
  temperature: number;
  rainfall: number;
  windSpeed: number;
  humidity: number;
  recordedAt: string;
  address?: string;
  district?: string;
  province?: string;
};

function WeatherCard() {
  const stored = useQuery<Weather[]>("/api/v1/weather-data");
  const [attempt, setAttempt] = useState(0);
  const [locating, setLocating] = useState(true);
  const [live, setLive] = useState<Weather | null>(null);
  const [liveError, setLiveError] = useState("");
  const [locationNote, setLocationNote] = useState("");

  useEffect(() => {
    let active = true;
    setLocating(true);
    setLive(null);
    setLiveError("");
    setLocationNote("");

    if (!navigator.geolocation) {
      setLocating(false);
      setLocationNote("This browser cannot share the current location.");
      return;
    }

    navigator.geolocation.getCurrentPosition(
      (position) => {
        if (!active) {
          return;
        }
        const latitude = position.coords.latitude.toFixed(6);
        const longitude = position.coords.longitude.toFixed(6);
        api<Weather>(`/api/v1/weather-data/current?latitude=${latitude}&longitude=${longitude}`, { method: "POST" })
          .then((observation) => {
            if (!active) {
              return;
            }
            setLive(observation);
          })
          .catch((reason: unknown) => {
            if (!active) {
              return;
            }
            setLiveError(reason instanceof Error ? reason.message : "Weather could not be recorded.");
          })
          .finally(() => {
            if (active) {
              setLocating(false);
            }
          });
      },
      () => {
        if (!active) {
          return;
        }
        setLocating(false);
        setLocationNote("Allow location access to record weather for this place.");
      },
      { enableHighAccuracy: false, maximumAge: 5 * 60 * 1000, timeout: 12000 },
    );

    return () => {
      active = false;
    };
  }, [attempt]);

  const fallback = [...rowsOf(stored.data)].sort((left, right) => right.recordedAt.localeCompare(left.recordedAt))[0];
  const latest = live ?? fallback;
  const loading = !latest && (locating || stored.loading);
  const error = latest ? "" : liveError || locationNote || stored.error;
  const place = latest ? placeLabel(latest) : "";

  return (
    <DashboardCard title="WEATHER DATA" icon={<CloudSun size={17} strokeWidth={2} />}>
      <AsyncNotice
        loading={loading}
        error={error}
        empty={!latest}
        emptyText="No weather observations are recorded."
        onRetry={() => {
          stored.reload();
          setAttempt((value) => value + 1);
        }}
      >
        {latest && (
          <div className="space-y-4 text-sm">
            <p className="text-xs font-medium text-slate-500 dark:text-slate-400">
              {live ? (place || "Current location") : `Latest observation${place ? ` · ${place}` : ""}`}
            </p>
            {!live && liveError && <p className="text-xs text-amber-700 dark:text-amber-300">{liveError}</p>}
            {!live && locationNote && <p className="text-xs text-slate-500">{locationNote}</p>}
            <Row icon={<Thermometer size={16} strokeWidth={2} className="text-rose-500" />} label="Temperature" value={`${metric(latest.temperature)}°C`} />
            <Row icon={<Droplets size={16} strokeWidth={2} className="text-sky-500" />} label="Rainfall" value={`${metric(latest.rainfall)} mm`} />
            <Row icon={<Wind size={16} strokeWidth={2} className="text-slate-400" />} label="Wind" value={`${metric(latest.windSpeed)} km/h`} />
            <Row icon={<CloudSun size={16} strokeWidth={2} className="text-sky-400" />} label="Humidity" value={`${metric(latest.humidity)}%`} />
            <p className="text-xs text-slate-500">Recorded {recordedLabel(latest.recordedAt)}</p>
          </div>
        )}
      </AsyncNotice>
    </DashboardCard>
  );
}

function placeLabel(weather: Weather): string {
  const district = weather.district?.trim();
  const province = weather.province?.trim();
  if (district && province) {
    return `${district}, ${province}`;
  }
  return district || weather.address?.trim() || "";
}

function metric(value: number): string {
  const number = Number(value);
  if (!Number.isFinite(number)) {
    return "—";
  }
  return Number(number.toFixed(1)).toString();
}

function recordedLabel(value: string): string {
  if (!value) {
    return "time not recorded";
  }
  return value.length >= 19 ? value.slice(0, 19) : value;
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
