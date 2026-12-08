import { useState, type FormEvent } from "react";
import { buttonClass, EnumSelect, Feedback, Field, inputClass, Panel, quietButtonClass, RecordList } from "../ui/FormBits";
import { api } from "../../lib/api";
import { label, nextDisasterStatus, riskLevel, vulnerabilityLevel, when } from "../../lib/catalog";
import { rowsOf, type PageBody } from "../../lib/records";
import { useFeedback } from "../../lib/useFeedback";
import { useQuery } from "../../lib/useQuery";

type Disaster = { id: string; disasterType: string; description: string; status?: string };
type Zone = {
  id: string;
  zoneName: string;
  affectedPopulation?: number;
  vulnerabilityLevel?: string;
  riskScore?: number;
  riskLevel?: string;
  disasterEventId: string;
  locationId: string;
};
type RiskEvent = {
  id: string;
  previousLevel?: string;
  newLevel?: string;
  source?: string;
  reason?: string;
  calculatedScore?: number;
  createdAt?: string;
};
type PlaceEvent = {
  id: string;
  previousAddress?: string;
  newAddress?: string;
  reason?: string;
  createdAt?: string;
};

export default function ZoneBoard({
  staff,
  disasters,
  onRefresh,
}: {
  staff: boolean;
  disasters: Disaster[];
  onRefresh: () => void;
}) {
  const zones = useQuery<Zone[] | PageBody<Zone>>("/api/v1/disaster-zones");
  const feedback = useFeedback();
  const [zoneId, setZoneId] = useState("");
  const [population, setPopulation] = useState("");
  const [vulnerability, setVulnerability] = useState("HIGH");
  const [overrideLevel, setOverrideLevel] = useState("HIGH");
  const [overrideReason, setOverrideReason] = useState("");
  const [history, setHistory] = useState<RiskEvent[] | null>(null);
  const [places, setPlaces] = useState<PlaceEvent[] | null>(null);
  const rows = rowsOf(zones.data);
  const selected = rows.find((zone) => zone.id === zoneId);

  function choose(id: string) {
    const zone = rows.find((item) => item.id === id);
    setZoneId(id);
    setHistory(null);
    setPlaces(null);
    if (zone) {
      setPopulation(zone.affectedPopulation != null ? String(zone.affectedPopulation) : "");
      setVulnerability(zone.vulnerabilityLevel || "HIGH");
    }
  }

  async function saveZone(event: FormEvent) {
    event.preventDefault();
    if (!selected) {
      return;
    }
    await feedback.run(async () => {
      await api(`/api/v1/disaster-zones/${selected.id}`, {
        method: "PUT",
        body: JSON.stringify({
          zoneName: selected.zoneName,
          disasterEventId: selected.disasterEventId,
          locationId: selected.locationId,
          affectedPopulation: population === "" ? undefined : Number(population),
          vulnerabilityLevel: vulnerability,
        }),
      });
      zones.reload();
      return `${selected.zoneName} updated. Risk is still calculated by the server unless you record an override.`;
    });
  }

  async function overrideRisk(event: FormEvent) {
    event.preventDefault();
    if (!selected) {
      return;
    }
    await feedback.run(async () => {
      await api(`/api/v1/disaster-zones/${selected.id}/risk-overrides`, {
        method: "POST",
        body: JSON.stringify({ riskLevel: overrideLevel, reason: overrideReason }),
      });
      zones.reload();
      return "Manual risk override recorded.";
    });
  }

  async function recalculate() {
    if (!selected) {
      return;
    }
    await feedback.run(async () => {
      await api(`/api/v1/disaster-zones/${selected.id}/risk-recalculations`, { method: "POST" });
      zones.reload();
      return "Risk recalculated from the recorded facts.";
    });
  }

  async function loadHistory() {
    if (!selected) {
      return;
    }
    await feedback.run(async () => {
      setHistory(await api<RiskEvent[]>(`/api/v1/disaster-zones/${selected.id}/risk-history`));
      return "Risk history loaded.";
    });
  }

  async function loadPlaceHistory() {
    if (!selected?.locationId) {
      return;
    }
    await feedback.run(async () => {
      setPlaces(await api<PlaceEvent[]>(`/api/v1/geo-locations/${selected.locationId}/events`));
      return "Location history loaded.";
    });
  }

  async function advanceDisaster(disaster: Disaster, status: string) {
    await feedback.run(async () => {
      const current = await api<Disaster & { startTime: string; locationId: string; severity?: string }>(`/api/v1/disaster-events/${disaster.id}`);
      await api(`/api/v1/disaster-events/${disaster.id}`, {
        method: "PUT",
        body: JSON.stringify({
          disasterType: current.disasterType,
          description: current.description,
          startTime: current.startTime,
          severity: current.severity,
          locationId: current.locationId,
          status,
        }),
      });
      onRefresh();
      return `${label(disaster.disasterType)} is now ${label(status)}.`;
    });
  }

  return (
    <Panel title="Affected zones">
      <p className="text-sm text-slate-500">
        Zones are named areas inside a disaster. Anyone can read the name, vulnerability, and risk. Officers change the facts and the risk record.
      </p>
      <Feedback message={feedback.message} error={feedback.error} />
      <RecordList
        selectedId={zoneId}
        onSelect={staff ? choose : undefined}
        rows={rows.map((zone) => {
          const disaster = disasters.find((item) => item.id === zone.disasterEventId);
          return {
            id: zone.id,
            title: zone.zoneName,
            detail: label(zone.riskLevel),
            columns: [
              { label: "Zone", value: zone.zoneName },
              { label: "Disaster", value: disaster ? label(disaster.disasterType) : "—" },
              { label: "Vulnerability", value: label(zone.vulnerabilityLevel) },
              { label: "Risk", value: label(zone.riskLevel || "UNASSESSED") },
              { label: "Score", value: zone.riskScore != null ? String(zone.riskScore) : "—" },
              { label: "People", value: zone.affectedPopulation != null ? String(zone.affectedPopulation) : "—" },
            ],
          };
        })}
      />
      {zones.loading && <p className="text-sm text-slate-500">Loading zones…</p>}
      {zones.error && <p className="text-sm text-red-600">{zones.error}</p>}
      {!zones.loading && !zones.error && rows.length === 0 && <p className="text-sm text-slate-500">No affected zones are recorded.</p>}

      {staff && (
        <div className="space-y-4">
          <h3 className="text-sm font-semibold text-slate-900 dark:text-white">Disaster status</h3>
          <div className="space-y-2">
            {disasters.map((disaster) => {
              const next = nextDisasterStatus[disaster.status ?? ""] ?? [];
              return (
                <div key={disaster.id} className="flex flex-wrap items-center gap-2">
                  <span className="text-sm text-slate-700 dark:text-slate-200">
                    {label(disaster.disasterType)} · {label(disaster.status)}
                  </span>
                  {next.map((status) => (
                    <button key={status} type="button" className={buttonClass} disabled={feedback.pending} onClick={() => advanceDisaster(disaster, status)}>
                      {label(status)}
                    </button>
                  ))}
                </div>
              );
            })}
            {disasters.length === 0 && <p className="text-sm text-slate-500">Register a disaster before changing its status.</p>}
          </div>

          {selected && (
            <>
              <form onSubmit={saveZone} className="grid gap-3 md:grid-cols-3">
                <Field label="Affected population">
                  <input className={inputClass} type="number" min={0} value={population} onChange={(event) => setPopulation(event.target.value)} />
                </Field>
                <Field label="Vulnerability">
                  <EnumSelect value={vulnerability} values={vulnerabilityLevel} onChange={setVulnerability} />
                </Field>
                <button className={`${buttonClass} self-end`} type="submit" disabled={feedback.pending}>Save zone facts</button>
              </form>
              <form onSubmit={overrideRisk} className="grid gap-3 md:grid-cols-3">
                <Field label="Manual risk">
                  <EnumSelect value={overrideLevel} values={riskLevel.filter((level) => level !== "UNASSESSED")} onChange={setOverrideLevel} />
                </Field>
                <Field label="Reason">
                  <input className={inputClass} value={overrideReason} required onChange={(event) => setOverrideReason(event.target.value)} />
                </Field>
                <button className={`${buttonClass} self-end`} type="submit" disabled={feedback.pending}>Record override</button>
              </form>
              <div className="flex flex-wrap gap-2">
                <button type="button" className={quietButtonClass} disabled={feedback.pending} onClick={recalculate}>Recalculate risk</button>
                <button type="button" className={quietButtonClass} disabled={feedback.pending} onClick={loadHistory}>Risk history</button>
                <button type="button" className={quietButtonClass} disabled={feedback.pending || !selected.locationId} onClick={loadPlaceHistory}>Location history</button>
              </div>
            </>
          )}
          {history && (
            <RecordList rows={history.map((row) => ({
              id: row.id,
              title: `${label(row.previousLevel)} to ${label(row.newLevel)}`,
              detail: label(row.source),
              columns: [
                { label: "From", value: label(row.previousLevel) },
                { label: "To", value: label(row.newLevel) },
                { label: "Source", value: label(row.source) },
                { label: "Reason", value: row.reason || "—" },
                { label: "When", value: when(row.createdAt) },
              ],
            }))} />
          )}
          {history && history.length === 0 && <p className="text-sm text-slate-500">No risk changes are recorded for this zone.</p>}
          {places && (
            <RecordList rows={places.map((row) => ({
              id: row.id,
              title: row.newAddress || "Location change",
              detail: row.reason || "",
              columns: [
                { label: "From", value: row.previousAddress || "—" },
                { label: "To", value: row.newAddress || "—" },
                { label: "Reason", value: row.reason || "—" },
                { label: "When", value: when(row.createdAt) },
              ],
            }))} />
          )}
          {places && places.length === 0 && <p className="text-sm text-slate-500">This location has no later corrections.</p>}
        </div>
      )}
    </Panel>
  );
}
