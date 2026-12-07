import { useState, type FormEvent } from "react";
import { buttonClass, Feedback, Field, inputClass, Panel, quietButtonClass, RecordList } from "../ui/FormBits";
import { api } from "../../lib/api";
import { rowsOf } from "../../lib/records";
import { useFeedback } from "../../lib/useFeedback";
import { useQuery } from "../../lib/useQuery";

type Donation = { id: string; type: string; status?: string };
type Item = { id: string; quantity: number; donationId: string; resourceId: string };
type Payment = { id: string; amount: number; currency: string; paymentMethod: string; donationId: string };
type Resource = { id: string; name: string };
type EventRow = { id: string; eventType: string; message?: string; createdAt?: string };

export default function DonationDesk({
  donations,
  admin,
  onChanged,
}: {
  donations: Donation[];
  admin: boolean;
  onChanged: () => void;
}) {
  const feedback = useFeedback();
  const resources = useQuery<Resource[]>("/api/v1/resources");
  const items = useQuery<Item[]>("/api/v1/donation-items");
  const payments = useQuery<Payment[]>("/api/v1/donation-payments");
  const donors = useQuery<{ id: string; name: string; email: string }[]>("/api/v1/donors");
  const [donationId, setDonationId] = useState("");
  const [events, setEvents] = useState<EventRow[] | null>(null);
  const [item, setItem] = useState({ donationId: "", resourceId: "", quantity: "1", inventoryId: "" });
  const [payment, setPayment] = useState({ amount: "", currency: "LKR", paymentMethod: "CASH", transactionReference: "", donationId: "" });

  async function decide(id: string, action: "verify" | "reject") {
    await feedback.run(async () => {
      const updated = await api<Donation>(`/api/v1/donations/${id}/${action}`, { method: "POST" });
      onChanged();
      return `Donation ${updated.id} is ${updated.status}.`;
    });
  }

  async function loadEvents() {
    await feedback.run(async () => {
      setEvents(await api<EventRow[]>(`/api/v1/donations/${donationId}/events`));
      return "Donation history loaded.";
    });
  }

  async function createItem(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      await api("/api/v1/donation-items", {
        method: "POST",
        body: JSON.stringify({
          donationId: item.donationId,
          resourceId: item.resourceId,
          quantity: Number(item.quantity),
          inventoryId: item.inventoryId || undefined,
        }),
      });
      items.reload();
      return "Donation item recorded.";
    });
  }

  async function createPayment(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      await api("/api/v1/donation-payments", {
        method: "POST",
        body: JSON.stringify({ ...payment, amount: Number(payment.amount) }),
      });
      payments.reload();
      return "Payment recorded. Only an administrator can write payment records.";
    });
  }

  return (
    <Panel title="Verification, items, and payments">
      <Feedback message={feedback.message} error={feedback.error} />
      {donations.filter((row) => !row.status || row.status === "PENDING").map((row) => (
        <div key={row.id} className="flex flex-wrap items-center gap-2 text-sm">
          <span>{row.type} · {row.id}</span>
          <button type="button" className={buttonClass} onClick={() => decide(row.id, "verify")}>Verify</button>
          <button type="button" className={quietButtonClass} onClick={() => decide(row.id, "reject")}>Reject</button>
        </div>
      ))}
      <div className="grid gap-3 md:grid-cols-[1fr_auto] md:items-end">
        <Field label="Donation id"><input className={inputClass} value={donationId} onChange={(event) => setDonationId(event.target.value)} /></Field>
        <button type="button" className={quietButtonClass} disabled={!donationId} onClick={loadEvents}>History</button>
      </div>
      {events && <RecordList rows={events.map((row) => ({ id: row.id, title: row.eventType, detail: row.message || row.createdAt || "" }))} />}
      <form onSubmit={createItem} className="grid gap-3 md:grid-cols-2">
        <Field label="Donation id"><input className={inputClass} value={item.donationId} required onChange={(event) => setItem({ ...item, donationId: event.target.value })} /></Field>
        <Field label="Resource">
          <select className={inputClass} value={item.resourceId} required onChange={(event) => setItem({ ...item, resourceId: event.target.value })}>
            <option value="">Select</option>
            {rowsOf(resources.data).map((resource) => <option key={resource.id} value={resource.id}>{resource.name}</option>)}
          </select>
        </Field>
        <Field label="Quantity"><input className={inputClass} type="number" min={1} value={item.quantity} onChange={(event) => setItem({ ...item, quantity: event.target.value })} required /></Field>
        <Field label="Inventory id"><input className={inputClass} value={item.inventoryId} onChange={(event) => setItem({ ...item, inventoryId: event.target.value })} /></Field>
        <button className={buttonClass} type="submit">Add donated goods</button>
      </form>
      <AsyncItems items={rowsOf(items.data)} error={items.error} loading={items.loading} />
      <RecordList rows={rowsOf(donors.data).map((donor) => ({ id: donor.id, title: donor.name, detail: donor.email }))} />
      {rowsOf(donors.data).length === 0 && !donors.loading && !donors.error && <p className="text-sm text-slate-500">No donors are recorded.</p>}
      {donors.error && <p className="text-sm text-red-600">{donors.error}</p>}
      {admin && (
        <form onSubmit={createPayment} className="grid gap-3 md:grid-cols-2">
          <Field label="Amount"><input className={inputClass} type="number" min={0} step="0.01" value={payment.amount} required onChange={(event) => setPayment({ ...payment, amount: event.target.value })} /></Field>
          <Field label="Currency">
            <select className={inputClass} value={payment.currency} onChange={(event) => setPayment({ ...payment, currency: event.target.value })}>
              <option>LKR</option><option>USD</option>
            </select>
          </Field>
          <Field label="Method">
            <select className={inputClass} value={payment.paymentMethod} onChange={(event) => setPayment({ ...payment, paymentMethod: event.target.value })}>
              <option>CASH</option><option>CARD</option>
            </select>
          </Field>
          <Field label="Reference"><input className={inputClass} value={payment.transactionReference} onChange={(event) => setPayment({ ...payment, transactionReference: event.target.value })} /></Field>
          <Field label="Donation id"><input className={inputClass} value={payment.donationId} required onChange={(event) => setPayment({ ...payment, donationId: event.target.value })} /></Field>
          <button className={`${buttonClass} self-end`} type="submit">Record payment</button>
        </form>
      )}
      {payments.error && <p className="text-sm text-red-600">{payments.error}</p>}
      <RecordList rows={rowsOf(payments.data).map((row) => ({
        id: row.id,
        title: `${row.amount} ${row.currency} · ${row.paymentMethod}`,
        detail: row.donationId,
      }))} />
      {rowsOf(payments.data).length === 0 && !payments.loading && !payments.error && (
        <p className="text-sm text-slate-500">No payments are recorded. An administrator records them.</p>
      )}
    </Panel>
  );
}

function AsyncItems({ items, error, loading }: { items: Item[]; error: string; loading: boolean }) {
  if (loading) return <p className="text-sm text-slate-500">Loading donation items…</p>;
  if (error) return <p className="text-sm text-red-600">{error}</p>;
  if (items.length === 0) return <p className="text-sm text-slate-500">No donation items are recorded.</p>;
  return <RecordList rows={items.map((row) => ({ id: row.id, title: `${row.quantity} units`, detail: `Donation ${row.donationId} · resource ${row.resourceId}` }))} />;
}
