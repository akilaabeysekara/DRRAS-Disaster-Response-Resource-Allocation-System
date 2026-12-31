import { useState } from "react";
import { Feedback, IdSelect, Panel, quietButtonClass, RecordList, secondaryButtonClass } from "../ui/FormBits";
import { api } from "../../lib/api";
import { label, when } from "../../lib/catalog";
import { rowsOf } from "../../lib/records";
import { useFeedback } from "../../lib/useFeedback";
import { useQuery } from "../../lib/useQuery";

type RequestRow = { id: string; status: string; priorityLevel?: string; emergencyType: string };
type EventRow = {
  id: string;
  eventType: string;
  message?: string;
  createdAt?: string;
  changeKind?: string;
  previousAccuracy?: string;
  newAccuracy?: string;
  captureSource?: string;
  reason?: string;
};
type Person = { id: string; name?: string; phone?: string; requestRole?: string };

export default function RequestTools() {
  const feedback = useFeedback();
  const requests = useQuery<RequestRow[]>("/api/v1/victim-requests");
  const [requestId, setRequestId] = useState("");
  const [events, setEvents] = useState<EventRow[] | null>(null);
  const [people, setPeople] = useState<Person[] | null>(null);
  const [located, setLocated] = useState<RequestRow[] | null>(null);
  const [open, setOpen] = useState<RequestRow[] | null>(null);

  async function load(kind: "events" | "people" | "located" | "open") {
    await feedback.run(async () => {
      if (kind === "events") {
        setEvents(await api<EventRow[]>(`/api/v1/victim-requests/${requestId}/events`));
        return "Request history loaded.";
      }
      if (kind === "people") {
        setPeople(await api<Person[]>(`/api/v1/victim-requests/${requestId}/people`));
        return "People on this request loaded.";
      }
      if (kind === "located") {
        setLocated(rowsOf(await api<RequestRow[]>("/api/v1/victim-requests/located")));
        return "Located requests loaded.";
      }
      setOpen(rowsOf(await api<RequestRow[]>("/api/v1/victim-requests/open")));
      return "Open requests loaded in priority order.";
    });
  }

  return (
    <Panel title="Queue, location, and history">
      <Feedback message={feedback.message} error={feedback.error} />
      <div className="flex flex-wrap gap-2">
        <button type="button" className={quietButtonClass} onClick={() => load("open")}>Open by priority</button>
        <button type="button" className={quietButtonClass} onClick={() => load("located")}>Located requests</button>
      </div>
      {open && <RecordList selectedId={requestId} onSelect={setRequestId} rows={open.map((row) => ({ id: row.id, title: `${row.priorityLevel ? label(row.priorityLevel) : "Unscored"} · ${label(row.emergencyType)}`, detail: label(row.status), columns: [{ label: "Priority", value: row.priorityLevel ? label(row.priorityLevel) : "Unscored" }, { label: "Type", value: label(row.emergencyType) }, { label: "Status", value: label(row.status) }, { label: "Id", value: row.id }] }))} />}
      {open && open.length === 0 && <p className="text-sm text-slate-500">No open requests are recorded.</p>}
      {located && <RecordList selectedId={requestId} onSelect={setRequestId} rows={located.map((row) => ({ id: row.id, title: row.emergencyType, detail: row.status, columns: [{ label: "Type", value: label(row.emergencyType) }, { label: "Priority", value: row.priorityLevel ? label(row.priorityLevel) : "Unscored" }, { label: "Status", value: label(row.status) }, { label: "Id", value: row.id }] }))} />}
      {located && located.length === 0 && <p className="text-sm text-slate-500">No requests have a map location.</p>}
      <div className="grid gap-3 md:grid-cols-[1fr_auto_auto] md:items-end">
        <IdSelect label="Request" required={false} value={requestId} onChange={setRequestId} options={rowsOf(requests.data).map((row) => ({ id: row.id, label: `${row.emergencyType} · ${row.status}`, fields: [{ label: "Id", value: row.id }, { label: "Type", value: row.emergencyType }, { label: "Status", value: row.status }, { label: "Priority", value: row.priorityLevel ?? "" }] }))} />
        <button type="button" className={secondaryButtonClass} disabled={!requestId} onClick={() => load("events")}>History</button>
        <button type="button" className={quietButtonClass} disabled={!requestId} onClick={() => load("people")}>People</button>
      </div>
      {events && <RecordList rows={events.map((row) => ({
        id: row.id,
        title: label(row.eventType),
        detail: row.message || "",
        columns: [
          { label: "Event", value: label(row.eventType) },
          { label: "Change", value: label(row.changeKind) },
          { label: "Accuracy", value: row.newAccuracy ? `${label(row.previousAccuracy)} to ${label(row.newAccuracy)}` : "-" },
          { label: "Source", value: label(row.captureSource) },
          { label: "Detail", value: row.message || row.reason || "-" },
          { label: "When", value: when(row.createdAt) },
        ],
      }))} />}
      {events && events.length === 0 && <p className="text-sm text-slate-500">No history is recorded for this request.</p>}
      {people && <RecordList rows={people.map((row) => ({ id: row.id, title: row.name || "Person", detail: row.phone ?? "", columns: [{ label: "Name", value: row.name || "-" }, { label: "Role", value: label(row.requestRole) }, { label: "Phone", value: row.phone || "-" }] }))} />}
      {people && people.length === 0 && <p className="text-sm text-slate-500">No people are linked to this request.</p>}
    </Panel>
  );
}
