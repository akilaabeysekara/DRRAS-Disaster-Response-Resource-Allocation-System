import { useState, type FormEvent } from "react";
import { buttonClass, Feedback, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList, TableActionButton, TableActions } from "../ui/FormBits";
import { api } from "../../lib/api";
import { label } from "../../lib/catalog";
import { districts } from "../../lib/districts";
import { rowsOf } from "../../lib/records";
import { useFeedback } from "../../lib/useFeedback";
import { useQuery } from "../../lib/useQuery";

type Inventory = { id: string; quantityAvailable: number; quantityReserved?: number; quantityFree?: number; resourceId: string };
type Resource = { id: string; name: string; unit: string };
type RequestRow = { id: string; emergencyType: string; status: string; contactName?: string; district?: string };
type Reservation = {
  id: string;
  quantity: number;
  status: string;
  inventoryId: string;
  victimRequestId: string;
  quantityAvailable?: number;
  quantityReserved?: number;
};
type Nearby = { id: string; resourceName?: string; resourceType?: string; availableQuantity?: number; district?: string; province?: string };

export default function StockHolds({
  inventory,
  resources,
  onChanged,
}: {
  inventory: Inventory[];
  resources: Resource[];
  onChanged: () => void;
}) {
  const requests = useQuery<RequestRow[]>("/api/v1/victim-requests");
  const feedback = useFeedback();
  const [inventoryId, setInventoryId] = useState("");
  const [requestId, setRequestId] = useState("");
  const [quantity, setQuantity] = useState("1");
  const [hold, setHold] = useState<Reservation | null>(null);
  const [district, setDistrict] = useState("");
  const [nearby, setNearby] = useState<Nearby[] | null>(null);

  const resourceName = (id: string) => resources.find((row) => row.id === id)?.name || id;

  async function reserve(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      const created = await api<Reservation>(`/api/v1/inventory/${inventoryId}/reservations`, {
        method: "POST",
        body: JSON.stringify({ victimRequestId: requestId, quantity: Number(quantity) }),
      });
      setHold(created);
      onChanged();
      return `Hold is ${label(created.status)}. Free stock is reduced until you allocate or cancel it.`;
    });
  }

  async function allocate() {
    if (!hold) {
      return;
    }
    await feedback.run(async () => {
      const updated = await api<Reservation>(`/api/v1/inventory/reservations/${hold.id}/allocate`, { method: "POST" });
      setHold(updated);
      onChanged();
      return `Hold is ${label(updated.status)}. The quantity is no longer free.`;
    });
  }

  async function cancel() {
    if (!hold) {
      return;
    }
    await feedback.run(async () => {
      const updated = await api<Reservation>(`/api/v1/inventory/reservations/${hold.id}/cancel`, { method: "POST" });
      setHold(updated);
      onChanged();
      return `Hold is ${label(updated.status)}. The quantity is free again.`;
    });
  }

  async function findNearby(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      const params = new URLSearchParams();
      if (district) {
        params.set("district", district);
      }
      setNearby(await api<Nearby[]>(`/api/v1/inventory/nearby?${params.toString()}`));
      return district ? `Stock in ${district} loaded.` : "Nearby stock loaded.";
    });
  }

  return (
    <Panel title="Stock holds">
      <p className="text-sm text-slate-500">
        A hold keeps quantity for one request. Allocate consumes it. Cancel releases it. Aid dispatch uses the same reservation record.
      </p>
      <Feedback message={feedback.message} error={feedback.error} />
      <form onSubmit={reserve} className="grid gap-3 md:grid-cols-3">
        <IdSelect
          label="Stock row"
          value={inventoryId}
          onChange={setInventoryId}
          options={inventory.map((row) => ({
            id: row.id,
            label: `${resourceName(row.resourceId)} · ${row.quantityFree ?? row.quantityAvailable} free`,
            fields: [
              { label: "Resource", value: resourceName(row.resourceId) },
              { label: "Free", value: String(row.quantityFree ?? row.quantityAvailable) },
              { label: "Reserved", value: String(row.quantityReserved ?? 0) },
            ],
          }))}
        />
        <IdSelect
          label="Victim request"
          value={requestId}
          onChange={setRequestId}
          options={rowsOf(requests.data).map((row) => ({
            id: row.id,
            label: `${row.contactName || label(row.emergencyType)} · ${label(row.status)}`,
            fields: [
              { label: "Type", value: label(row.emergencyType) },
              { label: "Status", value: label(row.status) },
              { label: "District", value: row.district || "-" },
            ],
          }))}
        />
        <Field label="Quantity">
          <input className={inputClass} type="number" min={1} value={quantity} onChange={(event) => setQuantity(event.target.value)} required />
        </Field>
        <button className={buttonClass} type="submit" disabled={feedback.pending}>Hold stock</button>
      </form>
      {requests.error && <p className="text-sm text-red-600">{requests.error}</p>}
      {hold && (
        <RecordList
          rows={[{
            id: hold.id,
            title: `${hold.quantity} held`,
            detail: label(hold.status),
            columns: [
              { label: "Quantity", value: String(hold.quantity) },
              { label: "Status", value: label(hold.status) },
              { label: "Stock", value: hold.inventoryId },
              { label: "Request", value: hold.victimRequestId },
              { label: "Available", value: hold.quantityAvailable != null ? String(hold.quantityAvailable) : "-" },
              { label: "Reserved", value: hold.quantityReserved != null ? String(hold.quantityReserved) : "-" },
              { label: "Id", value: hold.id },
            ],
            actions: hold.status === "ACTIVE" ? (
              <TableActions>
                <TableActionButton action="Allocate" disabled={feedback.pending} onClick={allocate} />
                <TableActionButton action="Cancel hold" disabled={feedback.pending} onClick={cancel} />
              </TableActions>
            ) : undefined,
          }]}
        />
      )}
      <form onSubmit={findNearby} className="grid gap-3 md:grid-cols-[16rem_auto] md:items-end">
        <Field label="District">
          <select className={inputClass} value={district} onChange={(event) => setDistrict(event.target.value)}>
            <option value="">Any district</option>
            {districts.map((item) => <option key={item}>{item}</option>)}
          </select>
        </Field>
        <button className={quietButtonClass} type="submit" disabled={feedback.pending}>Find stock</button>
      </form>
      {nearby && (
        <RecordList rows={nearby.map((row) => ({
          id: row.id,
          title: row.resourceName || "Stock",
          detail: label(row.resourceType),
          columns: [
            { label: "Resource", value: row.resourceName || "-" },
            { label: "Type", value: label(row.resourceType) },
            { label: "Available", value: row.availableQuantity != null ? String(row.availableQuantity) : "-" },
            { label: "District", value: row.district || "-" },
            { label: "Province", value: row.province || "-" },
          ],
        }))} />
      )}
      {nearby && nearby.length === 0 && <p className="text-sm text-slate-500">No stock matches that district.</p>}
    </Panel>
  );
}
