import { useState, type FormEvent } from "react";
import { buttonClass, Feedback, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList } from "../ui/FormBits";
import { api } from "../../lib/api";
import { useFeedback } from "../../lib/useFeedback";

type Inventory = { id: string; quantityAvailable: number; quantityReserved?: number; quantityFree?: number; resourceId: string };
type Movement = { id: string; movementType: string; quantity: number; reason?: string; createdAt?: string };
type Reconciliation = { consistent: boolean; finding?: string; onHandQuantity?: number; ledgerOnHandQuantity?: number };

export default function StockDesk({ inventory }: { inventory: Inventory[] }) {
  const feedback = useFeedback();
  const [inventoryId, setInventoryId] = useState("");
  const [movements, setMovements] = useState<Movement[] | null>(null);
  const [reconciliation, setReconciliation] = useState<Reconciliation | null>(null);
  const [low, setLow] = useState<Inventory[] | null>(null);
  const [threshold, setThreshold] = useState("10");
  const [transfer, setTransfer] = useState({ sourceInventoryId: "", destinationInventoryId: "", quantity: "1", reason: "" });
  const [adjust, setAdjust] = useState({ quantityOnHand: "", reason: "" });
  const [reservationId, setReservationId] = useState("");

  const options = inventory.map((row) => ({
    id: row.id,
    label: `${row.quantityFree ?? row.quantityAvailable} free · ${row.id.slice(0, 8)}`,
  }));

  async function loadLow(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await feedback.run(async () => {
      setLow(await api<Inventory[]>(`/api/v1/inventory/low-stock?threshold=${encodeURIComponent(threshold)}`));
      return "Low-stock rows loaded.";
    });
  }

  async function loadMovements() {
    await feedback.run(async () => {
      const payload = await api<Movement[] | { content?: Movement[] }>(`/api/v1/inventory/${inventoryId}/movements`);
      setMovements(Array.isArray(payload) ? payload : payload.content ?? []);
      return "Stock movements loaded.";
    });
  }

  async function reconcile() {
    await feedback.run(async () => {
      setReconciliation(await api<Reconciliation>(`/api/v1/inventory/${inventoryId}/reconciliation`));
      return "Reconciliation loaded. It does not change quantities.";
    });
  }

  async function submitTransfer(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await feedback.run(async () => {
      const result = await api<{ transferId: string }>("/api/v1/inventory/transfers", {
        method: "POST",
        body: JSON.stringify({ ...transfer, quantity: Number(transfer.quantity) }),
      });
      return `Transfer ${result.transferId} recorded.`;
    });
  }

  async function submitAdjust(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await feedback.run(async () => {
      await api(`/api/v1/inventory/${inventoryId}/adjustments`, {
        method: "POST",
        body: JSON.stringify({ quantityOnHand: Number(adjust.quantityOnHand), reason: adjust.reason }),
      });
      return "On-hand quantity adjusted.";
    });
  }

  async function cancelReservation() {
    await feedback.run(async () => {
      const reservation = await api<{ id: string; status: string }>(`/api/v1/inventory/reservations/${reservationId}/cancel`, { method: "POST" });
      return `Reservation ${reservation.id} is ${reservation.status}.`;
    });
  }

  async function returnStock(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await feedback.run(async () => {
      await api(`/api/v1/inventory/reservations/${reservationId}/returns`, {
        method: "POST",
        body: JSON.stringify({ quantity: Number(form.get("quantity")), reason: form.get("reason") }),
      });
      return "Return recorded against the delivered reservation.";
    });
  }

  return (
    <Panel title="Stock movements">
      <Feedback message={feedback.message} error={feedback.error} />
      <form onSubmit={loadLow} className="grid gap-3 md:grid-cols-[12rem_auto] md:items-end">
        <Field label="Low-stock threshold"><input className={inputClass} type="number" min={0} value={threshold} onChange={(event) => setThreshold(event.target.value)} required /></Field>
        <button className={buttonClass} type="submit">Find low stock</button>
      </form>
      {low && <RecordList selectedId={inventoryId} onSelect={setInventoryId} rows={low.map((row) => ({ id: row.id, title: `${row.quantityAvailable} on hand`, detail: row.id, columns: [{ label: "On hand", value: String(row.quantityAvailable) }, { label: "Free", value: String(row.quantityFree ?? row.quantityAvailable) }, { label: "Reserved", value: String(row.quantityReserved ?? 0) }, { label: "Resource", value: row.resourceId }, { label: "Id", value: row.id }] }))} />}
      {low && low.length === 0 && <p className="text-sm text-slate-500">No inventory is at or below that threshold.</p>}
      <IdSelect label="Inventory row" value={inventoryId} onChange={setInventoryId} required={false} options={options} />
      <div className="flex flex-wrap gap-2">
        <button type="button" className={quietButtonClass} disabled={!inventoryId} onClick={loadMovements}>Movements</button>
        <button type="button" className={quietButtonClass} disabled={!inventoryId} onClick={reconcile}>Reconcile</button>
      </div>
      {movements && <RecordList rows={movements.map((row) => ({ id: row.id, title: `${row.movementType} · ${row.quantity}`, detail: row.reason || row.createdAt || row.id, columns: [{ label: "Type", value: row.movementType }, { label: "Quantity", value: String(row.quantity) }, { label: "Reason", value: row.reason || "-" }, { label: "When", value: row.createdAt || "-" }, { label: "Id", value: row.id }] }))} />}
      {movements && movements.length === 0 && <p className="text-sm text-slate-500">No movements are recorded for this row.</p>}
      {reconciliation && (
        <p className="text-sm text-slate-600 dark:text-slate-300">
          {reconciliation.consistent ? "Ledger matches the row." : "Ledger does not match the row."} {reconciliation.finding} On hand {reconciliation.onHandQuantity}, ledger {reconciliation.ledgerOnHandQuantity}.
        </p>
      )}
      <form onSubmit={submitTransfer} className="grid gap-3 md:grid-cols-2">
        <IdSelect label="From" value={transfer.sourceInventoryId} onChange={(value) => setTransfer({ ...transfer, sourceInventoryId: value })} options={options} />
        <IdSelect label="To" value={transfer.destinationInventoryId} onChange={(value) => setTransfer({ ...transfer, destinationInventoryId: value })} options={options} />
        <Field label="Quantity"><input className={inputClass} type="number" min={1} value={transfer.quantity} onChange={(event) => setTransfer({ ...transfer, quantity: event.target.value })} required /></Field>
        <Field label="Reason"><input className={inputClass} value={transfer.reason} required onChange={(event) => setTransfer({ ...transfer, reason: event.target.value })} /></Field>
        <button className={buttonClass} type="submit">Transfer stock</button>
      </form>
      <form onSubmit={submitAdjust} className="grid gap-3 md:grid-cols-3">
        <Field label="New on-hand quantity"><input className={inputClass} type="number" min={0} value={adjust.quantityOnHand} required onChange={(event) => setAdjust({ ...adjust, quantityOnHand: event.target.value })} /></Field>
        <Field label="Adjustment reason"><input className={inputClass} value={adjust.reason} required onChange={(event) => setAdjust({ ...adjust, reason: event.target.value })} /></Field>
        <button className={`${buttonClass} self-end`} type="submit" disabled={!inventoryId}>Adjust</button>
      </form>
      <Field label="Reservation id"><input className={inputClass} value={reservationId} onChange={(event) => setReservationId(event.target.value)} /></Field>
      <button type="button" className={quietButtonClass} disabled={!reservationId} onClick={cancelReservation}>Cancel reservation</button>
      <form onSubmit={returnStock} className="grid gap-3 md:grid-cols-3">
        <Field label="Return quantity"><input className={inputClass} name="quantity" type="number" min={1} required /></Field>
        <Field label="Return reason"><input className={inputClass} name="reason" required /></Field>
        <button className={`${buttonClass} self-end`} type="submit" disabled={!reservationId}>Record return</button>
      </form>
    </Panel>
  );
}
