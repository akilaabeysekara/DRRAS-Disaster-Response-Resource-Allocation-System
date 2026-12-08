import { useState, type FormEvent } from "react";
import { AsyncNotice, buttonClass, Feedback, Field, inputClass, Panel, RecordList, SectionTabs } from "../components/ui/FormBits";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { districts, provinces } from "../lib/districts";
import { rowsOf } from "../lib/records";
import { isStaff } from "../lib/roles";
import { useSectionTab } from "../lib/sectionTab";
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
  district?: string;
  province?: string;
};

const weatherTabs = ["observations", "record"] as const;

export default function WeatherPage() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const [tab, setTab] = useSectionTab(weatherTabs, "observations");
  const visible = staff && tab === "record" ? "record" : "observations";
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
    locationId: "",
  });
  const [editingWeatherId, setEditingWeatherId] = useState("");
  const rows = [...rowsOf(weather.data)].sort((left, right) => right.recordedAt.localeCompare(left.recordedAt));

  async function createObservation(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      if (editingWeatherId && form.locationId) {
        await api(`/api/v1/weather-data/${editingWeatherId}`, {
          method: "PUT",
          body: JSON.stringify({
            temperature: Number(form.temperature),
            rainfall: Number(form.rainfall),
            windSpeed: Number(form.windSpeed),
            humidity: Number(form.humidity),
            recordedAt: form.recordedAt.length === 16 ? `${form.recordedAt}:00` : form.recordedAt,
            locationId: form.locationId,
          }),
        });
        weather.reload();
        return "Weather observation updated.";
      }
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
      <Feedback message={feedback.message} error={feedback.error} />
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
      {visible === "observations" && (
      <Panel title="Weather observations">
        <AsyncNotice loading={weather.loading} error={weather.error} empty={rows.length === 0} emptyText="No weather observations are recorded." onRetry={weather.reload}>
          <RecordList
            selectedId={editingWeatherId}
            onSelect={staff ? (id) => {
              const row = rows.find((item) => item.id === id);
              if (!row) {
                return;
              }
              setEditingWeatherId(row.id);
              setForm({
                temperature: String(row.temperature),
                rainfall: String(row.rainfall),
                windSpeed: String(row.windSpeed),
                humidity: String(row.humidity),
                recordedAt: (row.recordedAt ?? "").slice(0, 16),
                latitude: "",
                longitude: "",
                address: "",
                district: row.district ?? "",
                province: row.province ?? "",
                locationId: row.locationId ?? "",
              });
              setTab("record");
            } : undefined}
            rows={rows.map((row) => ({
              id: row.id,
              title: `${row.temperature}°C`,
              detail: row.recordedAt,
              columns: [
                { label: "Temperature", value: String(row.temperature) },
                { label: "Rain", value: String(row.rainfall) },
                { label: "Wind", value: String(row.windSpeed) },
                { label: "Humidity", value: String(row.humidity) },
                { label: "Place", value: [row.district, row.province].filter(Boolean).join(", ") },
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
            <button className={`${buttonClass} self-end`} type="submit" disabled={feedback.pending}>{editingWeatherId ? "Update observation" : "Save observation"}</button>
          </form>
        </Panel>
      )}
    </div>
  );
}
