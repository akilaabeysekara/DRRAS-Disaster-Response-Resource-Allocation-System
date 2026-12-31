import { useState, type FormEvent } from "react";
import { AsyncNotice, buttonClass, Feedback, Field, inputClass, Panel, RecordList, SectionTabs, textareaClass } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { rowsOf } from "../lib/records";
import { urgentFirst } from "../lib/urgency";
import { isStaff } from "../lib/roles";
import { useSectionTab } from "../lib/sectionTab";
import { useFeedback } from "../lib/useFeedback";
import { useQuery } from "../lib/useQuery";

type Report = {
  id: string;
  damageType: string;
  description?: string;
  affectedFacilities?: string;
  estimatedCost?: number;
  disasterEventId: string;
};
type Disaster = { id: string; disasterType: string; description: string };

const damageTypes = ["INFRASTRUCTURE", "HOUSING", "COMMERCIAL", "ROAD", "BRIDGE", "ELECTRICITY", "WATER_SUPPLY", "COMMUNICATION", "AGRICULTURE", "OTHER"];

const damageTabs = ["reports", "record"] as const;

export default function DamagePage() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const [tab, setTab] = useSectionTab(damageTabs, "reports");
  const visible = staff && tab === "record" ? "record" : "reports";
  const reports = useQuery<Report[]>("/api/v1/damage-reports");
  const disasters = useQuery<Disaster[]>(staff ? "/api/v1/disaster-events" : null);
  const feedback = useFeedback();
  const [form, setForm] = useState({ damageType: "HOUSING", description: "", affectedFacilities: "", estimatedCost: "", disasterEventId: "" });
  const [editingReportId, setEditingReportId] = useState("");
  const rows = rowsOf(reports.data);

  async function createReport(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      const body = {
        damageType: form.damageType,
        description: form.description,
        affectedFacilities: form.affectedFacilities,
        estimatedCost: Number(form.estimatedCost),
        disasterEventId: form.disasterEventId,
      };
      if (editingReportId) {
        await api(`/api/v1/damage-reports/${editingReportId}`, { method: "PUT", body: JSON.stringify(body) });
        reports.reload();
        return "Damage report updated.";
      }
      await api("/api/v1/damage-reports", { method: "POST", body: JSON.stringify(body) });
      reports.reload();
      return "Damage report recorded.";
    });
  }

  return (
    <PageLayout>
      {staff && (
        <SectionTabs
          label="Damage sections"
          value={visible}
          onChange={setTab}
          tabs={[
            { id: "reports", label: "Reports" },
            { id: "record", label: "Record" },
          ]}
        />
      )}
      <Feedback message={feedback.message} error={feedback.error} />
      {visible === "reports" && (
      <Panel title="Damage reports">
        <p className="text-sm text-slate-500">
          {staff
            ? "Officers see the description, facilities, and estimated cost."
            : "The public list shows the damage type and disaster. Descriptions and costs stay with officers."}
        </p>
        <AsyncNotice loading={reports.loading} error={reports.error} empty={rows.length === 0} emptyText="No damage reports are recorded." onRetry={reports.reload}>
          <RecordList
            selectedId={editingReportId}
            onSelect={staff ? (id) => {
              const row = rows.find((item) => item.id === id);
              if (!row) {
                return;
              }
              setEditingReportId(row.id);
              setForm({
                damageType: row.damageType,
                description: row.description ?? "",
                affectedFacilities: row.affectedFacilities ?? "",
                estimatedCost: row.estimatedCost != null ? String(row.estimatedCost) : "",
                disasterEventId: row.disasterEventId,
              });
              setTab("record");
            } : undefined}
            rows={rows.map((row) => ({
              id: row.id,
              title: row.damageType,
              detail: row.description ?? "",
              columns: [
                { label: "Type", value: row.damageType },
                { label: "Description", value: row.description ?? "" },
                { label: "Facilities", value: row.affectedFacilities ?? "" },
                { label: "Cost", value: row.estimatedCost != null ? String(row.estimatedCost) : "" },
                { label: "Disaster", value: row.disasterEventId },
                { label: "Id", value: row.id },
              ],
            }))}
          />
        </AsyncNotice>
      </Panel>
      )}
      {visible === "record" && (
        <Panel title="Record damage">
          <form onSubmit={createReport} className="grid gap-3 md:grid-cols-2">
            <Field label="Type">
              <select className={inputClass} value={form.damageType} onChange={(event) => setForm({ ...form, damageType: event.target.value })}>
                {damageTypes.map((type) => <option key={type}>{type}</option>)}
              </select>
            </Field>
            <Field label="Disaster">
              <select className={inputClass} value={form.disasterEventId} required onChange={(event) => setForm({ ...form, disasterEventId: event.target.value })}>
                <option value="">Select a disaster</option>
                {urgentFirst(disasters.data ?? []).map((disaster) => (
                  <option key={disaster.id} value={disaster.id}>{disaster.disasterType} · {disaster.description}</option>
                ))}
              </select>
            </Field>
            <Field label="Description"><textarea className={textareaClass} value={form.description} required onChange={(event) => setForm({ ...form, description: event.target.value })} /></Field>
            <Field label="Affected facilities"><input className={inputClass} value={form.affectedFacilities} onChange={(event) => setForm({ ...form, affectedFacilities: event.target.value })} /></Field>
            <Field label="Estimated cost"><input className={inputClass} type="number" min={0} value={form.estimatedCost} onChange={(event) => setForm({ ...form, estimatedCost: event.target.value })} /></Field>
            <button className={`${buttonClass} self-end`} type="submit" disabled={feedback.pending}>{editingReportId ? "Update report" : "Save report"}</button>
          </form>
        </Panel>
      )}
    </PageLayout>
  );
}
