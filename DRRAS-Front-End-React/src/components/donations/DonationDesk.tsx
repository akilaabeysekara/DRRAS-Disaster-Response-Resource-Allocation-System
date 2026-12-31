import { useState, type FormEvent } from "react";
import { AcceptedCardRow, isShownCardBrand, type AcceptedCard } from "./CardMarks";
import { buttonClass, Feedback, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList, TableActionButton, TableActions } from "../ui/FormBits";
import { useAnnounce } from "../../lib/alerts";
import { label } from "../../lib/catalog";
import { api } from "../../lib/api";
import { rowsOf } from "../../lib/records";
import { useFeedback } from "../../lib/useFeedback";
import { useQuery } from "../../lib/useQuery";

type Donation = { id: string; type: string; status?: string; donorId?: string };
type Donor = { id: string; name: string; email: string; phone?: string };
type Item = { id: string; quantity: number; donationId: string; resourceId: string };
type Payment = { id: string; amount: number; currency: string; paymentMethod: string; donationId: string; cardBrand?: string; cardLast4?: string; status?: string; transactionReference?: string };
type Resource = { id: string; name: string };
type EventRow = { id: string; eventType: string; message?: string; createdAt?: string };

export default function DonationDesk({
  donations,
  donors,
  admin,
  onChanged,
  section,
}: {
  donations: Donation[];
  donors: Donor[];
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
  const [donationId, setDonationId] = useState("");
  const [events, setEvents] = useState<EventRow[] | null>(null);
  const [item, setItem] = useState({ donationId: "", resourceId: "", quantity: "1", inventoryId: "" });
  const [payment, setPayment] = useState({ amount: "", currency: "LKR", method: "CASH", cardLast4: "", transactionReference: "", donationId: "" });
  useAnnounce(payments.error || items.error);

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
  const pending = donations.filter((row) => !row.status || row.status === "PENDING");

  function donorOf(donorId?: string): Donor | undefined {
    return donors.find((donor) => donor.id === donorId);
  }

  function paymentOf(donationId: string): Payment | undefined {
    return rowsOf(payments.data).find((payment) => payment.donationId === donationId);
  }

  function goodsOf(donationId: string): string {
    const lines = rowsOf(items.data).filter((item) => item.donationId === donationId);
    if (lines.length === 0) {
      return "-";
    }
    return lines.map((item) => {
      const resource = rowsOf(resources.data).find((row) => row.id === item.resourceId);
      return `${item.quantity} ${resource?.name || item.resourceId}`;
    }).join(", ");
  }

  function donorDetails(donor?: Donor): string {
    if (!donor) {
      return "-";
    }
    return [donor.name, donor.email, donor.phone].filter(Boolean).join(" · ") || "-";
  }

  function methodOf(payment?: Payment): string {
    if (!payment) {
      return "-";
    }
    return [
      payment.paymentMethod,
      payment.cardBrand,
      payment.cardLast4 ? `ending ${payment.cardLast4}` : null,
      payment.status,
    ].filter(Boolean).join(" · ");
  }

  return (
    <Panel title={title}>
      <Feedback message={feedback.message} error={feedback.error} />
      {section === "verify" && (
        <>
          <RecordList
            rows={pending.map((row) => {
              const donor = donorOf(row.donorId);
              const payment = paymentOf(row.id);
              return {
                id: row.id,
                title: donor?.name || label(row.type),
                detail: row.id,
                columns: [
                  { label: "Donor", value: donorDetails(donor) },
                  { label: "Type", value: label(row.type) },
                  { label: "Status", value: label(row.status || "PENDING") },
                  { label: "Amount", value: payment ? `${payment.amount} ${payment.currency}` : "-" },
                  { label: "Method", value: methodOf(payment) },
                  { label: "Goods", value: goodsOf(row.id) },
                  { label: "Reference", value: payment?.transactionReference || "-" },
                  { label: "Id", value: row.id },
                ],
                actions: (
                  <TableActions>
                    <TableActionButton action="Verify" onClick={() => decide(row.id, "verify")} />
                    <TableActionButton action="Reject" onClick={() => decide(row.id, "reject")} />
                  </TableActions>
                ),
              };
            })}
          />
          {pending.length === 0 && (
            <p className="text-sm text-slate-500">No donations are waiting for verification.</p>
          )}
          <div className="grid gap-3 md:grid-cols-[1fr_auto] md:items-end">
            <IdSelect label="Donation" value={donationId} required={false} onChange={setDonationId} options={donations.map((row) => {
              const donor = donorOf(row.donorId);
              return {
                id: row.id,
                label: `${donor?.name || row.type} · ${row.status ?? "recorded"}`,
                fields: [
                  { label: "Id", value: row.id },
                  { label: "Name", value: donor?.name ?? "" },
                  { label: "Email", value: donor?.email ?? "" },
                  { label: "Phone", value: donor?.phone ?? "" },
                  { label: "Type", value: row.type },
                  { label: "Status", value: row.status ?? "" },
                ],
              };
            })} />
            <button type="button" className={quietButtonClass} disabled={!donationId} onClick={loadEvents}>History</button>
          </div>
          {events && <RecordList rows={events.map((row) => ({ id: row.id, title: row.eventType, detail: row.message || row.createdAt || "", columns: [{ label: "Event", value: label(row.eventType) }, { label: "Detail", value: row.message || "-" }, { label: "When", value: row.createdAt || "-" }] }))} />}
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
            columns: [
              { label: "Amount", value: String(row.amount) },
              { label: "Currency", value: row.currency },
              { label: "Method", value: row.paymentMethod },
              { label: "Status", value: row.status || "-" },
              { label: "Card", value: [row.cardBrand, row.cardLast4 ? `ending ${row.cardLast4}` : null].filter(Boolean).join(" ") || "-" },
              { label: "Donation", value: row.donationId },
              { label: "Id", value: row.id },
            ],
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
  return <RecordList rows={items.map((row) => ({ id: row.id, title: `${row.quantity} units`, detail: `Donation ${row.donationId} · resource ${row.resourceId}`, columns: [{ label: "Quantity", value: String(row.quantity) }, { label: "Donation", value: row.donationId }, { label: "Resource", value: row.resourceId }, { label: "Id", value: row.id }] }))} />;
}
