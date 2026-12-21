import { useState, type FormEvent } from "react";
import { AcceptedCardRow, isShownCardBrand, type AcceptedCard } from "./CardMarks";
import { ActionRow, buttonClass, Feedback, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList } from "../ui/FormBits";
import { useAnnounce } from "../../lib/alerts";
import { label } from "../../lib/catalog";
import { api } from "../../lib/api";
import { rowsOf } from "../../lib/records";
import { useFeedback } from "../../lib/useFeedback";
import { useQuery } from "../../lib/useQuery";

type Donation = { id: string; type: string; status?: string };
type Item = { id: string; quantity: number; donationId: string; resourceId: string };
type Payment = { id: string; amount: number; currency: string; paymentMethod: string; donationId: string; cardBrand?: string; cardLast4?: string; status?: string };
type Resource = { id: string; name: string };
type EventRow = { id: string; eventType: string; message?: string; createdAt?: string };

export default function DonationDesk({
  donations,
  admin,
  onChanged,
  section,
}: {
  donations: Donation[];
  admin: boolean;
  onChanged: () => void;
  section: "verify" | "items" | "payments";
}) {
  const feedback = useFeedback();
  const resources = useQuery<Resource[]>("/api/v1/resources");
  const inventory = useQuery<{ id: string; resourceId: string; quantityAvailable: number }[]>("/api/v1/inventory");
  const items = useQuery<Item[]>("/api/v1/donation-items");
  const payments = useQuery<Payment[]>("/api/v1/donation-payments");
  const acceptedCards = useQuery<AcceptedCard[]>("/api/v1/donation-payments/accepted-cards");
  const donors = useQuery<{ id: string; name: string; email: string }[]>("/api/v1/donors");
  const [donationId, setDonationId] = useState("");
  const [events, setEvents] = useState<EventRow[] | null>(null);
  const [item, setItem] = useState({ donationId: "", resourceId: "", quantity: "1", inventoryId: "" });
  const [payment, setPayment] = useState({ amount: "", currency: "LKR", method: "CASH", cardLast4: "", transactionReference: "", donationId: "" });
  useAnnounce(donors.error || payments.error || items.error);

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
      const card = payment.method !== "CASH";
      const saved = await api<{ receiptEmail?: string }>("/api/v1/donation-payments", {
        method: "POST",
        body: JSON.stringify({
          amount: Number(payment.amount),
          currency: payment.currency,
          paymentMethod: card ? "CARD" : "CASH",
          cardBrand: card ? payment.method : undefined,
          cardLast4: card ? payment.cardLast4 : undefined,
          transactionReference: payment.transactionReference,
          donationId: payment.donationId,
        }),
      });
      payments.reload();
      return saved.receiptEmail
        ? `Payment recorded. Receipt sent to ${saved.receiptEmail}.`
        : "Payment recorded. A receipt email could not be sent.";
    });
  }

  const title = section === "items" ? "Donated goods" : section === "payments" ? "Payments" : "Verify donations";

  return (
    <Panel title={title}>
      <Feedback message={feedback.message} error={feedback.error} />
      {section === "verify" && (
        <>
          <div className="space-y-2">
            {donations.filter((row) => !row.status || row.status === "PENDING").map((row) => (
              <ActionRow key={row.id} label={label(row.type)} detail={row.id}>
                <button type="button" className={buttonClass} onClick={() => decide(row.id, "verify")}>Verify</button>
                <button type="button" className={quietButtonClass} onClick={() => decide(row.id, "reject")}>Reject</button>
              </ActionRow>
            ))}
          </div>
          <div className="grid gap-3 md:grid-cols-[1fr_auto] md:items-end">
            <IdSelect label="Donation" value={donationId} required={false} onChange={setDonationId} options={donations.map((row) => ({ id: row.id, label: `${row.type} · ${row.status ?? "recorded"}`, fields: [{ label: "Id", value: row.id }, { label: "Type", value: row.type }, { label: "Status", value: row.status ?? "" }] }))} />
            <button type="button" className={quietButtonClass} disabled={!donationId} onClick={loadEvents}>History</button>
          </div>
          {events && <RecordList rows={events.map((row) => ({ id: row.id, title: row.eventType, detail: row.message || row.createdAt || "" }))} />}
          <RecordList rows={rowsOf(donors.data).map((donor) => ({ id: donor.id, title: donor.name, detail: donor.email }))} />
          {rowsOf(donors.data).length === 0 && !donors.loading && !donors.error && <p className="text-sm text-slate-500">No donors are recorded.</p>}
          {donors.error && <p className="text-sm text-red-600">{donors.error}</p>}
        </>
      )}
      {section === "items" && (
        <>
          <form onSubmit={createItem} className="grid gap-3 md:grid-cols-2">
            <IdSelect label="Donation" value={item.donationId} onChange={(id) => setItem({ ...item, donationId: id })} options={donations.map((row) => ({ id: row.id, label: `${row.type} · ${row.status ?? "recorded"}`, fields: [{ label: "Id", value: row.id }, { label: "Type", value: row.type }] }))} />
            <Field label="Resource">
              <select className={inputClass} value={item.resourceId} required onChange={(event) => setItem({ ...item, resourceId: event.target.value })}>
                <option value="">Select</option>
                {rowsOf(resources.data).map((resource) => <option key={resource.id} value={resource.id}>{resource.name}</option>)}
              </select>
            </Field>
            <Field label="Quantity"><input className={inputClass} type="number" min={1} value={item.quantity} onChange={(event) => setItem({ ...item, quantity: event.target.value })} required /></Field>
            <IdSelect label="Inventory" required={false} value={item.inventoryId} onChange={(id) => { const stock = (inventory.data ?? []).find((row) => row.id === id); setItem({ ...item, inventoryId: id, resourceId: stock?.resourceId || item.resourceId }); }} options={(inventory.data ?? []).map((row) => ({ id: row.id, label: `${row.quantityAvailable} available`, fields: [{ label: "Id", value: row.id }, { label: "Resource", value: row.resourceId }, { label: "Available", value: String(row.quantityAvailable) }] }))} />
            <button className={buttonClass} type="submit">Add donated goods</button>
          </form>
          <AsyncItems items={rowsOf(items.data)} error={items.error} loading={items.loading} />
        </>
      )}
      {section === "payments" && admin && (
        <form onSubmit={createPayment} className="grid gap-3 md:grid-cols-2">
          <Field label="Amount"><input className={inputClass} type="number" min={0} step="0.01" value={payment.amount} required onChange={(event) => setPayment({ ...payment, amount: event.target.value })} /></Field>
          <Field label="Currency">
            <select className={inputClass} value={payment.currency} onChange={(event) => setPayment({ ...payment, currency: event.target.value })}>
              <option>LKR</option><option>USD</option>
            </select>
          </Field>
          <div className="md:col-span-2">
            <AcceptedCardRow cards={acceptedCards.data ?? []} active={payment.method === "CASH" ? null : payment.method} />
          </div>
          <Field label="Method">
            <select className={inputClass} value={payment.method} onChange={(event) => setPayment({ ...payment, method: event.target.value })}>
              <option value="CASH">Cash</option>
              {(acceptedCards.data ?? []).filter((card) => isShownCardBrand(card.code)).map((card) => <option key={card.code} value={card.code}>{card.name}</option>)}
            </select>
          </Field>
          {payment.method !== "CASH" && (
            <Field label="Last four digits">
              <input className={inputClass} inputMode="numeric" maxLength={4} value={payment.cardLast4} required onChange={(event) => setPayment({ ...payment, cardLast4: event.target.value })} />
            </Field>
          )}
          <Field label="Reference"><input className={inputClass} value={payment.transactionReference} onChange={(event) => setPayment({ ...payment, transactionReference: event.target.value })} /></Field>
          <IdSelect label="Donation" value={payment.donationId} onChange={(id) => setPayment({ ...payment, donationId: id })} options={donations.map((row) => ({ id: row.id, label: `${row.type} · ${row.status ?? "recorded"}`, fields: [{ label: "Id", value: row.id }, { label: "Type", value: row.type }] }))} />
          <button className={`${buttonClass} self-end`} type="submit">Record payment</button>
        </form>
      )}
      {section === "payments" && (
        <>
          {payments.error && <p className="text-sm text-red-600">{payments.error}</p>}
          <RecordList rows={rowsOf(payments.data).map((row) => ({
            id: row.id,
            title: `${row.amount} ${row.currency} · ${row.paymentMethod}${row.status ? ` · ${row.status}` : ""}`,
            detail: [row.cardBrand, row.cardLast4 ? `ending ${row.cardLast4}` : null, row.donationId].filter(Boolean).join(" · "),
          }))} />
          {rowsOf(payments.data).length === 0 && !payments.loading && !payments.error && (
            <p className="text-sm text-slate-500">No payments are recorded.</p>
          )}
        </>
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
