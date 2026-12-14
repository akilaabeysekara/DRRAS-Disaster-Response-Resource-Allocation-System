import { useState, type FormEvent } from "react";
import { ActionRow, AsyncNotice, buttonClass, dangerButtonClass, Feedback, Field, inputClass, Panel, quietButtonClass, RecordList, SectionTabs, textareaClass } from "../components/ui/FormBits";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { rowsOf } from "../lib/records";
import { urgentFirst } from "../lib/urgency";
import { isAdmin, isStaff } from "../lib/roles";
import { useSectionTab } from "../lib/sectionTab";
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
const alertTabs = ["alerts", "publish"] as const;

export default function AlertsPage() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const admin = isAdmin(session?.role);
  const [tab, setTab] = useSectionTab(alertTabs, "alerts");
  const visible = staff && tab === "publish" ? "publish" : "alerts";
  const [page, setPage] = useState(0);
  const alerts = useQuery<Alert[]>("/api/v1/alerts");
  const disasters = useQuery<Disaster[]>(staff ? "/api/v1/disaster-events" : null);
  const feedback = useFeedback();
  const [form, setForm] = useState({ title: "", message: "", severity: "HIGH", disasterEventId: "", active: true });
  const [editingAlertId, setEditingAlertId] = useState("");
  const pageSize = 8;
  const allRows = rowsOf(alerts.data);
  const pageCount = Math.max(1, Math.ceil(allRows.length / pageSize));
  const currentPage = Math.min(page, pageCount - 1);
  const rows = allRows.slice(currentPage * pageSize, currentPage * pageSize + pageSize);

  async function createAlert(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      if (editingAlertId) {
        await api(`/api/v1/alerts/${editingAlertId}`, { method: "PUT", body: JSON.stringify(form) });
        alerts.reload();
        return "Alert updated.";
      }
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
      <Feedback message={feedback.message} error={feedback.error} />
      {staff && (
        <SectionTabs
          label="Alert sections"
          value={visible}
          onChange={setTab}
          tabs={[
            { id: "alerts", label: "Alerts" },
            { id: "publish", label: "Publish" },
          ]}
        />
      )}
      {visible === "alerts" && (
      <Panel title="Alerts">
        <p className="text-sm text-slate-500">Active warnings are public. Publishing and withdrawing them is an officer action. Deletion is limited to administrators.</p>
        <AsyncNotice loading={alerts.loading} error={alerts.error} empty={rows.length === 0} emptyText="No alerts are recorded." onRetry={alerts.reload}>
          <RecordList
            selectedId={editingAlertId}
            onSelect={staff ? (id) => {
              const row = rows.find((item) => item.id === id);
              if (!row) {
                return;
              }
              setEditingAlertId(row.id);
              setForm({ title: row.title, message: row.message, severity: row.severity, disasterEventId: row.disasterEventId, active: row.active });
              setTab("publish");
            } : undefined}
            rows={rows.map((row) => ({
              id: row.id,
              title: row.title,
              detail: row.message,
              columns: [
                { label: "Title", value: row.title },
                { label: "Severity", value: row.severity },
                { label: "Active", value: row.active ? "Yes" : "No" },
                { label: "Message", value: row.message },
              ],
            }))}
          />
          {staff && (
            <div className="space-y-2">
              {rows.map((row) => (
                <ActionRow key={row.id} label={row.title} detail={row.severity}>
                  <button type="button" className={quietButtonClass} onClick={() => setActive(row, !row.active)}>
                    {row.active ? "Withdraw" : "Republish"}
                  </button>
                  {admin && <button type="button" className={dangerButtonClass} onClick={() => remove(row.id)}>Delete</button>}
                </ActionRow>
              ))}
            </div>
          )}
        </AsyncNotice>
        {allRows.length > pageSize && (
          <div className="flex items-center gap-2 text-sm">
            <button type="button" className={quietButtonClass} disabled={currentPage === 0} onClick={() => setPage((value) => Math.max(0, value - 1))}>Previous</button>
            <span>Page {currentPage + 1} of {pageCount} · {allRows.length} alerts</span>
            <button type="button" className={quietButtonClass} disabled={currentPage >= pageCount - 1} onClick={() => setPage((value) => value + 1)}>Next</button>
          </div>
        )}
      </Panel>
      )}
      {visible === "publish" && (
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
                {urgentFirst(disasters.data ?? []).map((disaster) => (
                  <option key={disaster.id} value={disaster.id}>{disaster.disasterType} · {disaster.description}</option>
                ))}
              </select>
            </Field>
            <Field label="Message"><textarea className={textareaClass} value={form.message} onChange={(event) => setForm({ ...form, message: event.target.value })} required /></Field>
            <button className={buttonClass} type="submit" disabled={feedback.pending}>{editingAlertId ? "Update alert" : "Publish"}</button>
          </form>
        </Panel>
      )}
    </div>
  );
}
