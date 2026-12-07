import { useState, type FormEvent } from "react";
import { AsyncNotice, buttonClass, dangerButtonClass, Feedback, Field, inputClass, Panel, quietButtonClass, RecordList, textareaClass } from "../components/ui/FormBits";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { pageOf, rowsOf } from "../lib/records";
import { isAdmin, isStaff } from "../lib/roles";
import { useFeedback } from "../lib/useFeedback";
import { useQuery } from "../lib/useQuery";

type Alert = {
  id: string;
  title: string;
  message: string;
  severity: string;
  disasterEventId: string;
  active: boolean;
};
type Disaster = { id: string; disasterType: string; description: string };

const severities = ["LOW", "MEDIUM", "HIGH", "CRITICAL"];

export default function AlertsPage() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const admin = isAdmin(session?.role);
  const [page, setPage] = useState(0);
  const alerts = useQuery<Alert[] | { content: Alert[]; page: number; totalPages: number; totalElements: number; first: boolean; last: boolean; size: number }>(
    `/api/v1/alerts?page=${page}&size=8&sort=createdAt,desc`,
  );
  const disasters = useQuery<Disaster[]>(staff ? "/api/v1/disaster-events" : null);
  const feedback = useFeedback();
  const [form, setForm] = useState({ title: "", message: "", severity: "HIGH", disasterEventId: "", active: true });
  const rows = rowsOf(alerts.data);
  const paging = pageOf(alerts.data);

  async function createAlert(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      await api("/api/v1/alerts", { method: "POST", body: JSON.stringify(form) });
      alerts.reload();
      return "Alert published.";
    });
  }

  async function setActive(row: Alert, active: boolean) {
    await feedback.run(async () => {
      await api(`/api/v1/alerts/${row.id}`, {
        method: "PUT",
        body: JSON.stringify({ ...row, active }),
      });
      alerts.reload();
      return active ? "Alert is active." : "Alert withdrawn from the active list.";
    });
  }

  async function remove(id: string) {
    if (!window.confirm("Delete this alert? This cannot be undone.")) {
      return;
    }
    await feedback.run(async () => {
      await api(`/api/v1/alerts/${id}`, { method: "DELETE" });
      alerts.reload();
      return "Alert deleted.";
    });
  }

  return (
    <div className="space-y-6">
      <Panel title="Alerts">
        <p className="text-sm text-slate-500">Active warnings are public. Publishing and withdrawing them is an officer action. Deletion is limited to administrators.</p>
        <Feedback message={feedback.message} error={feedback.error} />
        <AsyncNotice loading={alerts.loading} error={alerts.error} empty={rows.length === 0} emptyText="No alerts are recorded." onRetry={alerts.reload}>
          <RecordList rows={rows.map((row) => ({
            id: row.id,
            title: `${row.active ? "Active" : "Inactive"} · ${row.severity} · ${row.title}`,
            detail: row.message,
          }))} />
          {staff && rows.map((row) => (
            <div key={row.id} className="flex flex-wrap gap-2">
              <button type="button" className={quietButtonClass} onClick={() => setActive(row, !row.active)}>
                {row.active ? "Withdraw" : "Republish"}
              </button>
              {admin && <button type="button" className={dangerButtonClass} onClick={() => remove(row.id)}>Delete</button>}
            </div>
          ))}
        </AsyncNotice>
        {paging && (
          <div className="flex items-center gap-2 text-sm">
            <button type="button" className={quietButtonClass} disabled={paging.first} onClick={() => setPage((value) => Math.max(0, value - 1))}>Previous</button>
            <span>Page {paging.page + 1} of {Math.max(paging.totalPages, 1)} · {paging.totalElements} alerts</span>
            <button type="button" className={quietButtonClass} disabled={paging.last} onClick={() => setPage((value) => value + 1)}>Next</button>
          </div>
        )}
      </Panel>
      {staff && (
        <Panel title="Publish an alert">
          <form onSubmit={createAlert} className="grid gap-3 md:grid-cols-2">
            <Field label="Title"><input className={inputClass} maxLength={100} value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} required /></Field>
            <Field label="Severity">
              <select className={inputClass} value={form.severity} onChange={(event) => setForm({ ...form, severity: event.target.value })}>
                {severities.map((severity) => <option key={severity}>{severity}</option>)}
              </select>
            </Field>
            <Field label="Disaster">
              <select className={inputClass} value={form.disasterEventId} onChange={(event) => setForm({ ...form, disasterEventId: event.target.value })} required>
                <option value="">Select a disaster</option>
                {(disasters.data ?? []).map((disaster) => (
                  <option key={disaster.id} value={disaster.id}>{disaster.disasterType} · {disaster.description}</option>
                ))}
              </select>
            </Field>
            <Field label="Message"><textarea className={textareaClass} value={form.message} onChange={(event) => setForm({ ...form, message: event.target.value })} required /></Field>
            <button className={buttonClass} type="submit" disabled={feedback.pending}>Publish</button>
          </form>
        </Panel>
      )}
    </div>
  );
}
