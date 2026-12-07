import { useState } from "react";
import { buttonClass, Feedback, Field, inputClass, Panel, quietButtonClass, RecordList } from "../ui/FormBits";
import { api } from "../../lib/api";
import { rowsOf } from "../../lib/records";
import { useFeedback } from "../../lib/useFeedback";

type RequestRow = { id: string; status: string; priorityLevel?: string; emergencyType: string };
type EventRow = { id: string; eventType: string; message?: string; createdAt?: string };
type Person = { id: string; name?: string; phone?: string; requestRole?: string };

export default function RequestTools() {
  const feedback = useFeedback();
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
      {open && <RecordList rows={open.map((row) => ({ id: row.id, title: `${row.priorityLevel ?? "unscored"} · ${row.emergencyType}`, detail: `${row.status} · ${row.id}` }))} />}
      {open && open.length === 0 && <p className="text-sm text-slate-500">No open requests are recorded.</p>}
      {located && <RecordList rows={located.map((row) => ({ id: row.id, title: row.emergencyType, detail: `${row.status} · ${row.id}` }))} />}
      {located && located.length === 0 && <p className="text-sm text-slate-500">No requests have a map location.</p>}
      <div className="grid gap-3 md:grid-cols-[1fr_auto_auto] md:items-end">
        <Field label="Request id"><input className={inputClass} value={requestId} onChange={(event) => setRequestId(event.target.value)} /></Field>
        <button type="button" className={buttonClass} disabled={!requestId} onClick={() => load("events")}>History</button>
        <button type="button" className={quietButtonClass} disabled={!requestId} onClick={() => load("people")}>People</button>
      </div>
      {events && <RecordList rows={events.map((row) => ({ id: row.id, title: row.eventType, detail: row.message || row.createdAt || "" }))} />}
      {events && events.length === 0 && <p className="text-sm text-slate-500">No history is recorded for this request.</p>}
      {people && <RecordList rows={people.map((row) => ({ id: row.id, title: row.name || row.id, detail: `${row.requestRole ?? "role not set"} · ${row.phone ?? ""}` }))} />}
      {people && people.length === 0 && <p className="text-sm text-slate-500">No people are linked to this request.</p>}
    </Panel>
  );
}
