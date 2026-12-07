import { useState, type FormEvent } from "react";
import { AsyncNotice, buttonClass, Feedback, Field, inputClass, Panel, RecordList } from "../components/ui/FormBits";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { districts, provinces } from "../lib/districts";
import { rowsOf } from "../lib/records";
import { isStaff } from "../lib/roles";
import { useFeedback } from "../lib/useFeedback";
import { useQuery } from "../lib/useQuery";

type Weather = {
  id: string;
  temperature: number;
  rainfall: number;
  windSpeed: number;
  humidity: number;
  recordedAt: string;
  locationId?: string;
};

export default function WeatherPage() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const weather = useQuery<Weather[]>("/api/v1/weather-data");
  const feedback = useFeedback();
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
  const rows = [...rowsOf(weather.data)].sort((left, right) => right.recordedAt.localeCompare(left.recordedAt));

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
      weather.reload();
      return "Weather observation recorded at the selected point.";
    });
  }

  return (
    <div className="space-y-6">
      <Panel title="Weather observations">
        <Feedback message={feedback.message} error={feedback.error} />
        <AsyncNotice loading={weather.loading} error={weather.error} empty={rows.length === 0} emptyText="No weather observations are recorded." onRetry={weather.reload}>
          <RecordList rows={rows.map((row) => ({
            id: row.id,
            title: `${row.temperature}°C · rain ${row.rainfall} · wind ${row.windSpeed} · humidity ${row.humidity}`,
            detail: row.recordedAt,
          }))} />
        </AsyncNotice>
      </Panel>
      {staff && (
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
    </div>
  );
}
