import { CloudSun, Droplets, Thermometer, Wind } from "lucide-react";
import { useEffect, useRef, useState, type ReactNode } from "react";
import DashboardCard from "./DashboardCard";
import { AsyncNotice } from "../ui/FormBits";
import { api } from "../../lib/api";
import { readCurrentDeviceLocation } from "../../lib/deviceLocation";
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
  const [locating, setLocating] = useState(false);
  const [live, setLive] = useState<Weather | null>(null);
  const [liveError, setLiveError] = useState("");
  const [locationNote, setLocationNote] = useState("");
  const mounted = useRef(true);
  useEffect(() => {
    mounted.current = true;
    return () => {
      mounted.current = false;
    };
  }, []);

  async function useCurrentLocation() {
    setLocating(true);
    setLiveError("");
    setLocationNote("");
    const fix = await readCurrentDeviceLocation();
    if (!mounted.current) {
      return;
    }
    if (!fix.ok) {
      setLocating(false);
      setLocationNote(fix.message);
      return;
    }
    const latitude = fix.latitude.toFixed(6);
    const longitude = fix.longitude.toFixed(6);
    try {
      const observation = await api<Weather>(
        `/api/v1/weather-data/current?latitude=${latitude}&longitude=${longitude}`,
        { method: "POST" },
      );
      if (mounted.current) {
        setLive(observation);
      }
    } catch (reason: unknown) {
      if (mounted.current) {
        setLiveError(reason instanceof Error ? reason.message : "Weather could not be recorded.");
      }
    } finally {
      if (mounted.current) {
        setLocating(false);
      }
    }
  }

  const fallback = [...rowsOf(stored.data)].sort((left, right) => right.recordedAt.localeCompare(left.recordedAt))[0];
  const latest = live ?? fallback;
  const loading = !latest && (locating || stored.loading);
  const error = latest ? "" : liveError || stored.error;
  const place = latest ? placeLabel(latest) : "";
  const locationKnown = Boolean(live) || Boolean(place);
  const showLocationButton = !stored.loading && !locationKnown;

  return (
    <DashboardCard title="WEATHER DATA" icon={<CloudSun size={17} strokeWidth={2} />}>
      {showLocationButton && (
        <div className="mb-3 space-y-2">
          <button type="button" className={locationButtonClass} disabled={locating} onClick={useCurrentLocation}>
            {locating ? "Finding location…" : "Use my current location"}
          </button>
          {locationNote && <p className="text-xs text-slate-500">{locationNote}</p>}
        </div>
      )}
      <AsyncNotice
        loading={loading}
        error={error}
        empty={!latest}
        emptyText="No weather observations are recorded."
        onRetry={stored.reload}
      >
        {latest && (
          <div className="flex h-full flex-col justify-between gap-3 text-sm">
            <p className="text-xs font-medium text-slate-500 dark:text-slate-400">
              {live ? (place || "Current location") : `Latest observation${place ? ` · ${place}` : ""}`}
            </p>
            {!live && liveError && <p className="text-xs text-amber-700 dark:text-amber-300">{liveError}</p>}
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

const locationButtonClass =
  "inline-flex h-7 items-center justify-center rounded-md border border-slate-300 bg-white px-2.5 text-xs font-medium text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-600 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200 dark:hover:bg-slate-800";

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
    return "-";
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
