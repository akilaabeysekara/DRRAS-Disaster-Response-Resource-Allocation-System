import { useState, type FormEvent } from "react";
import { buttonClass, EnumSelect, Feedback, Field, inputClass, Panel, RecordList, TableActionButton, TableActions } from "../ui/FormBits";
import { api } from "../../lib/api";
import { label, riskLevel, vulnerabilityLevel, when } from "../../lib/catalog";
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
  focusedId = "",
  onRefresh,
}: {
  staff: boolean;
  disasters: Disaster[];
  focusedId?: string;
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
  const activeZoneId = zoneId || focusedId;
  const selected = rows.find((zone) => zone.id === activeZoneId);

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
    const populationValue = zoneId ? population : (selected.affectedPopulation != null ? String(selected.affectedPopulation) : population);
    const vulnerabilityValue = zoneId ? vulnerability : (selected.vulnerabilityLevel || vulnerability);
    await feedback.run(async () => {
      await api(`/api/v1/disaster-zones/${selected.id}`, {
        method: "PUT",
        body: JSON.stringify({
          zoneName: selected.zoneName,
          disasterEventId: selected.disasterEventId,
          locationId: selected.locationId,
          affectedPopulation: populationValue === "" ? undefined : Number(populationValue),
          vulnerabilityLevel: vulnerabilityValue,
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

  async function recalculate(zone: Zone) {
    choose(zone.id);
    await feedback.run(async () => {
      await api(`/api/v1/disaster-zones/${zone.id}/risk-recalculations`, { method: "POST" });
      zones.reload();
      onRefresh();
      return "Risk recalculated from the recorded facts.";
    });
  }

  async function loadHistory(zone: Zone) {
    choose(zone.id);
    await feedback.run(async () => {
      setHistory(await api<RiskEvent[]>(`/api/v1/disaster-zones/${zone.id}/risk-history`));
      return "Risk history loaded.";
    });
  }

  async function loadPlaceHistory(zone: Zone) {
    choose(zone.id);
    if (!zone.locationId) {
      return;
    }
    await feedback.run(async () => {
      setPlaces(await api<PlaceEvent[]>(`/api/v1/geo-locations/${zone.locationId}/events`));
      return "Location history loaded.";
    });
  }

  return (
    <Panel title="Affected zones">
      <p className="text-sm text-slate-500">
        Zones are named areas inside a disaster. Anyone can read the name, vulnerability, and risk. Officers change the facts and the risk record.
      </p>
      <Feedback message={feedback.message} error={feedback.error} />
      <RecordList
        selectedId={activeZoneId}
        onSelect={staff ? choose : undefined}
        rows={rows.map((zone) => {
          const disaster = disasters.find((item) => item.id === zone.disasterEventId);
          return {
            id: zone.id,
            title: zone.zoneName,
            detail: label(zone.riskLevel),
            columns: [
              { label: "Zone", value: zone.zoneName },
              { label: "Disaster", value: disaster ? label(disaster.disasterType) : "-" },
              { label: "Disaster status", value: disaster ? label(disaster.status) : "-" },
              { label: "Vulnerability", value: label(zone.vulnerabilityLevel) },
              { label: "Risk", value: label(zone.riskLevel || "UNASSESSED") },
              { label: "Score", value: zone.riskScore != null ? String(zone.riskScore) : "-" },
              { label: "People", value: zone.affectedPopulation != null ? String(zone.affectedPopulation) : "-" },
              { label: "Id", value: zone.id },
            ],
            actions: staff ? (
              <TableActions>
                <TableActionButton action="Recalculate" disabled={feedback.pending} onClick={() => recalculate(zone)} />
                <TableActionButton action="Risk history" disabled={feedback.pending} onClick={() => loadHistory(zone)} />
                <TableActionButton action="Location history" disabled={feedback.pending || !zone.locationId} onClick={() => loadPlaceHistory(zone)} />
              </TableActions>
            ) : undefined,
          };
        })}
      />
      {zones.loading && <p className="text-sm text-slate-500">Loading zones…</p>}
      {zones.error && <p className="text-sm text-red-600">{zones.error}</p>}
      {!zones.loading && !zones.error && rows.length === 0 && <p className="text-sm text-slate-500">No affected zones are recorded.</p>}

      {staff && selected && (
        <div className="space-y-3">
          <form onSubmit={saveZone} className="grid gap-3 md:grid-cols-3">
            <Field label="Affected population">
              <input
                className={inputClass}
                type="number"
                min={0}
                value={zoneId ? population : (selected.affectedPopulation != null ? String(selected.affectedPopulation) : population)}
                onChange={(event) => {
                  if (!zoneId) {
                    choose(selected.id);
                  }
                  setPopulation(event.target.value);
                }}
              />
            </Field>
            <Field label="Vulnerability">
              <EnumSelect
                value={zoneId ? vulnerability : (selected.vulnerabilityLevel || vulnerability)}
                values={vulnerabilityLevel}
                onChange={(next) => {
                  if (!zoneId) {
                    choose(selected.id);
                  }
                  setVulnerability(next);
                }}
              />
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
        </div>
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
            { label: "Score", value: row.calculatedScore != null ? String(row.calculatedScore) : "-" },
            { label: "Reason", value: row.reason || "-" },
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
            { label: "From", value: row.previousAddress || "-" },
            { label: "To", value: row.newAddress || "-" },
            { label: "Reason", value: row.reason || "-" },
            { label: "When", value: when(row.createdAt) },
          ],
        }))} />
      )}
      {places && places.length === 0 && <p className="text-sm text-slate-500">This location has no later corrections.</p>}
    </Panel>
  );
}
