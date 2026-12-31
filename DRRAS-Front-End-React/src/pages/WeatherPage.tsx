import { useEffect, useState, type FormEvent } from "react";
import { useSearchParams } from "react-router-dom";
import { AsyncNotice, buttonClass, Feedback, Field, inputClass, Panel, RecordList, SectionTabs } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { when } from "../lib/catalog";
import { districts, provinces } from "../lib/districts";
import { isStaff } from "../lib/roles";
import { useSectionTab } from "../lib/sectionTab";
import { useFeedback } from "../lib/useFeedback";
import { useQuery } from "../lib/useQuery";

type CityWeather = {
  city: string;
  district: string;
  province: string;
  temperature: number;
  rainfall: number;
  windSpeed: number;
  humidity: number;
  recordedAt: string;
};

type WeatherObservation = {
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

const weatherTabs = ["observations", "record"] as const;
const cityRefreshMs = 10 * 60 * 1000;
const provinceOrder = new Map<string, number>(provinces.map((province, index) => [province, index]));

function compareCities(left: CityWeather, right: CityWeather): number {
  const province = (provinceOrder.get(left.province) ?? 99) - (provinceOrder.get(right.province) ?? 99);
  if (province !== 0) {
    return province;
  }
  const district = left.district.localeCompare(right.district);
  if (district !== 0) {
    return district;
  }
  return left.city.localeCompare(right.city);
}

export default function WeatherPage() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const [params] = useSearchParams();
  const observationId = params.get("id") ?? "";
  const observation = useQuery<WeatherObservation>(observationId ? `/api/v1/weather-data/${observationId}` : null);
  const [tab, setTab] = useSectionTab(weatherTabs, "observations");
  const visible = staff && tab === "record" ? "record" : "observations";
  const feedback = useFeedback();
  const [cities, setCities] = useState<CityWeather[]>([]);
  const [citiesLoading, setCitiesLoading] = useState(true);
  const [citiesError, setCitiesError] = useState("");
  const [citiesAttempt, setCitiesAttempt] = useState(0);
  const [form, setForm] = useState({
    temperature: "",
    rainfall: "",
    windSpeed: "",
    humidity: "",
    recordedAt: "",
    latitude: "",
    longitude: "",
    address: "",
    district: "",
    province: "",
  });

  async function createObservation(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      const location = await api<{ id: string }>("/api/v1/geo-locations", {
        method: "POST",
        body: JSON.stringify({
          latitude: Number(form.latitude),
          longitude: Number(form.longitude),
          address: form.address,
          district: form.district,
          province: form.province,
        }),
      });
      const recordedAt = form.recordedAt.length === 16 ? `${form.recordedAt}:00` : form.recordedAt;
      await api("/api/v1/weather-data", {
        method: "POST",
        body: JSON.stringify({
          temperature: Number(form.temperature),
          rainfall: Number(form.rainfall),
          windSpeed: Number(form.windSpeed),
          humidity: Number(form.humidity),
          recordedAt,
          locationId: location.id,
        }),
      });
      return "Weather observation recorded at the selected point.";
    });
  }

  useEffect(() => {
    let active = true;

    async function loadCities(background: boolean) {
      if (!background) {
        setCitiesLoading(true);
        setCitiesError("");
      }
      try {
        const next = await api<CityWeather[]>("/api/v1/weather-data/cities");
        if (!active) {
          return;
        }
        setCities(Array.isArray(next) ? [...next].sort(compareCities) : []);
        setCitiesError("");
      } catch (reason: unknown) {
        if (!active || background) {
          return;
        }
        setCities([]);
        setCitiesError(reason instanceof Error ? reason.message : "Live weather could not be loaded.");
      } finally {
        if (active) {
          setCitiesLoading(false);
        }
      }
    }

    void loadCities(false);
    const timer = window.setInterval(() => {
      void loadCities(true);
    }, cityRefreshMs);
    return () => {
      active = false;
      window.clearInterval(timer);
    };
  }, [citiesAttempt]);

  return (
    <PageLayout>
      {staff && (
        <SectionTabs
          label="Weather sections"
          value={visible}
          onChange={setTab}
          tabs={[
            { id: "observations", label: "Observations" },
            { id: "record", label: "Record" },
          ]}
        />
      )}
      <Feedback message={feedback.message} error={feedback.error} />
      {visible === "observations" && observationId && (
        <Panel title="Selected observation">
          <AsyncNotice
            loading={observation.loading}
            error={observation.error}
            empty={!observation.data}
            emptyText="That weather observation is not recorded."
            onRetry={observation.reload}
          >
            {observation.data && (
              <RecordList
                selectedId={observation.data.id}
                rows={[{
                  id: observation.data.id,
                  title: observation.data.district || observation.data.address || "Weather observation",
                  detail: observation.data.province || "",
                  columns: [
                    { label: "Address", value: observation.data.address || "-" },
                    { label: "District", value: observation.data.district || "-" },
                    { label: "Province", value: observation.data.province || "-" },
                    { label: "Temperature", value: String(observation.data.temperature) },
                    { label: "Rain", value: String(observation.data.rainfall) },
                    { label: "Wind", value: String(observation.data.windSpeed) },
                    { label: "Humidity", value: String(observation.data.humidity) },
                    { label: "Recorded", value: when(observation.data.recordedAt) },
                    { label: "Id", value: observation.data.id },
                  ],
                }]}
              />
            )}
          </AsyncNotice>
        </Panel>
      )}
      {visible === "observations" && (
      <Panel title="Weather observations">
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Live OpenWeather readings for all 25 districts, sorted by province. The list refreshes every 10 minutes.
        </p>
        <AsyncNotice
          loading={citiesLoading}
          error={citiesError}
          empty={cities.length === 0}
          emptyText="Live weather for Sri Lanka's 25 districts is not available."
          onRetry={() => setCitiesAttempt((value) => value + 1)}
        >
          <RecordList
            rows={cities.map((row) => ({
              id: `${row.province}-${row.district}`,
              title: row.district,
              detail: row.province,
              columns: [
                { label: "Province", value: row.province },
                { label: "District", value: row.district },
                { label: "City", value: row.city },
                { label: "Temperature", value: String(row.temperature) },
                { label: "Rain", value: String(row.rainfall) },
                { label: "Wind", value: String(row.windSpeed) },
                { label: "Humidity", value: String(row.humidity) },
                { label: "Recorded", value: row.recordedAt },
              ],
            }))}
          />
        </AsyncNotice>
      </Panel>
      )}
      {visible === "record" && (
        <Panel title="Record an observation">
          <form onSubmit={createObservation} className="grid gap-3 md:grid-cols-3">
            <Field label="Temperature"><input className={inputClass} type="number" step="0.1" value={form.temperature} required onChange={(event) => setForm({ ...form, temperature: event.target.value })} /></Field>
            <Field label="Rainfall"><input className={inputClass} type="number" step="0.1" min={0} value={form.rainfall} required onChange={(event) => setForm({ ...form, rainfall: event.target.value })} /></Field>
            <Field label="Wind"><input className={inputClass} type="number" step="0.1" min={0} value={form.windSpeed} required onChange={(event) => setForm({ ...form, windSpeed: event.target.value })} /></Field>
            <Field label="Humidity"><input className={inputClass} type="number" step="0.1" min={0} value={form.humidity} required onChange={(event) => setForm({ ...form, humidity: event.target.value })} /></Field>
            <Field label="Recorded at"><input className={inputClass} type="datetime-local" value={form.recordedAt} required onChange={(event) => setForm({ ...form, recordedAt: event.target.value })} /></Field>
            <Field label="Latitude"><input className={inputClass} value={form.latitude} required onChange={(event) => setForm({ ...form, latitude: event.target.value })} /></Field>
            <Field label="Longitude"><input className={inputClass} value={form.longitude} required onChange={(event) => setForm({ ...form, longitude: event.target.value })} /></Field>
            <Field label="Address"><input className={inputClass} value={form.address} required onChange={(event) => setForm({ ...form, address: event.target.value })} /></Field>
            <Field label="District">
              <select className={inputClass} value={form.district} required onChange={(event) => setForm({ ...form, district: event.target.value })}>
                <option value="">Select a district</option>
                {districts.map((district) => <option key={district}>{district}</option>)}
              </select>
            </Field>
            <Field label="Province">
              <select className={inputClass} value={form.province} required onChange={(event) => setForm({ ...form, province: event.target.value })}>
                <option value="">Select a province</option>
                {provinces.map((province) => <option key={province}>{province}</option>)}
              </select>
            </Field>
            <button className={`${buttonClass} self-end`} type="submit" disabled={feedback.pending}>Save observation</button>
          </form>
        </Panel>
      )}
    </PageLayout>
  );
}
