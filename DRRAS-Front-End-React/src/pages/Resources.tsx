import { useState, type FormEvent } from "react";
import StockDesk from "../components/resources/StockDesk";
import { AsyncNotice, buttonClass, Field, inputClass, Panel, RecordList } from "../components/ui/FormBits";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { isStaff } from "../lib/roles";
import { districts, provinces } from "../lib/districts";
import { useQuery } from "../lib/useQuery";

type Resource = { id: string; name: string; unit: string; type: string };
type Inventory = { id: string; quantityAvailable: number; quantityReserved?: number; quantityFree?: number; resourceId: string };
type Reservation = { id: string; quantity: number; status: string };

const resourceTypes = ["FOOD", "WATER", "MEDICINE_KIT", "CLOTHES", "SHELTER_SUPPLIES", "HYGIENE_KIT", "FIRST_AID_KIT", "BLANKETS", "EMERGENCY_KIT", "OTHER"];

export default function Resources() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const resources = useQuery<Resource[]>(staff ? "/api/v1/resources" : null);
  const inventory = useQuery<Inventory[]>(staff ? "/api/v1/inventory" : null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [resourceForm, setResourceForm] = useState({ name: "", unit: "units", type: "FOOD" });
  const [stockForm, setStockForm] = useState({
    resourceId: "",
    quantity: "1",
    latitude: "",
    longitude: "",
    address: "",
    district: "",
    province: "",
  });
  const [reserveForm, setReserveForm] = useState({ inventoryId: "", victimRequestId: "", quantity: "1" });

  async function run(action: () => Promise<void>) {
    setError("");
    setMessage("");
    try {
      await action();
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Request failed");
    }
  }

  async function createResource(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      await api("/api/v1/resources", { method: "POST", body: JSON.stringify(resourceForm) });
      setMessage("Resource catalogue updated.");
      resources.reload();
    });
  }

  async function createStock(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const location = await api<{ id: string }>("/api/v1/geo-locations", {
        method: "POST",
        body: JSON.stringify({
          latitude: Number(stockForm.latitude),
          longitude: Number(stockForm.longitude),
          address: stockForm.address,
          district: stockForm.district,
          province: stockForm.province,
        }),
      });
      await api("/api/v1/inventory", {
        method: "POST",
        body: JSON.stringify({
          resourceId: stockForm.resourceId,
          quantityAvailable: Number(stockForm.quantity),
          locationId: location.id,
        }),
      });
      setMessage("Inventory was placed at the recorded location. It appears on the map.");
      inventory.reload();
    });
  }

  async function receive(inventoryId: string) {
    const quantity = Number(window.prompt("Quantity to receive", "1"));
    if (!Number.isFinite(quantity) || quantity <= 0) {
      return;
    }
    await run(async () => {
      await api(`/api/v1/inventory/${inventoryId}/receipts`, {
        method: "POST",
        body: JSON.stringify({ quantity }),
      });
      setMessage("Receipt recorded.");
      inventory.reload();
    });
  }

  async function reserve(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const reservation = await api<Reservation>(`/api/v1/inventory/${reserveForm.inventoryId}/reservations`, {
        method: "POST",
        body: JSON.stringify({
          victimRequestId: reserveForm.victimRequestId,
          quantity: Number(reserveForm.quantity),
        }),
      });
      setMessage(`Reserved ${reservation.quantity}. Reservation ${reservation.id} is ${reservation.status}. Allocation still requires a person to confirm it.`);
    });
  }

  async function allocate() {
    const reservationId = window.prompt("Reservation id to allocate");
    if (!reservationId) {
      return;
    }
    await run(async () => {
      const reservation = await api<Reservation>(`/api/v1/inventory/reservations/${reservationId}/allocate`, { method: "POST" });
      setMessage(`Reservation ${reservation.id} is ${reservation.status}.`);
      inventory.reload();
    });
  }

  return (
    <div className="space-y-6">
      <Panel title="Resources and inventory">
        {!staff && <p className="text-sm text-slate-500">Inventory locations and quantities are visible to officers and administrators. The map shows the same locations.</p>}
        {error && <p className="text-sm text-red-600">{error}</p>}
        {message && <p className="text-sm text-emerald-700">{message}</p>}
      </Panel>
      {staff && (
        <>
          <Panel title="Catalogue">
            <form onSubmit={createResource} className="grid gap-3 md:grid-cols-4">
              <Field label="Name"><input className={inputClass} value={resourceForm.name} onChange={(event) => setResourceForm({ ...resourceForm, name: event.target.value })} required /></Field>
              <Field label="Unit"><input className={inputClass} value={resourceForm.unit} onChange={(event) => setResourceForm({ ...resourceForm, unit: event.target.value })} required /></Field>
              <Field label="Type">
                <select className={inputClass} value={resourceForm.type} onChange={(event) => setResourceForm({ ...resourceForm, type: event.target.value })}>
                  {resourceTypes.map((type) => <option key={type}>{type}</option>)}
                </select>
              </Field>
              <button className={`${buttonClass} self-end`} type="submit">Add resource</button>
            </form>
            <AsyncNotice loading={resources.loading} error={resources.error} empty={(resources.data ?? []).length === 0} emptyText="No resources are catalogued.">
              <RecordList rows={(resources.data ?? []).map((row) => ({ id: row.id, title: row.name, detail: `${row.type} · ${row.unit} · ${row.id}` }))} />
            </AsyncNotice>
          </Panel>
          <Panel title="Located stock">
            <form onSubmit={createStock} className="grid gap-3 md:grid-cols-3">
              <Field label="Resource id"><input className={inputClass} value={stockForm.resourceId} onChange={(event) => setStockForm({ ...stockForm, resourceId: event.target.value })} required /></Field>
              <Field label="Quantity"><input className={inputClass} type="number" min={0} value={stockForm.quantity} onChange={(event) => setStockForm({ ...stockForm, quantity: event.target.value })} required /></Field>
              <Field label="Latitude"><input className={inputClass} value={stockForm.latitude} onChange={(event) => setStockForm({ ...stockForm, latitude: event.target.value })} required /></Field>
              <Field label="Longitude"><input className={inputClass} value={stockForm.longitude} onChange={(event) => setStockForm({ ...stockForm, longitude: event.target.value })} required /></Field>
              <Field label="Address"><input className={inputClass} value={stockForm.address} onChange={(event) => setStockForm({ ...stockForm, address: event.target.value })} required /></Field>
              <Field label="District">
                <select className={inputClass} value={stockForm.district} onChange={(event) => setStockForm({ ...stockForm, district: event.target.value })} required>
                  <option value="">Select a district</option>
                  {districts.map((district) => <option key={district}>{district}</option>)}
                </select>
              </Field>
              <Field label="Province">
                <select className={inputClass} value={stockForm.province} onChange={(event) => setStockForm({ ...stockForm, province: event.target.value })} required>
                  <option value="">Select a province</option>
                  {provinces.map((province) => <option key={province}>{province}</option>)}
                </select>
              </Field>
              <button className={`${buttonClass} self-end`} type="submit">Place inventory</button>
            </form>
            <AsyncNotice loading={inventory.loading} error={inventory.error} empty={(inventory.data ?? []).length === 0} emptyText="No inventory rows are recorded.">
              <RecordList rows={(inventory.data ?? []).map((row) => ({
                id: row.id,
                title: `${row.quantityFree ?? row.quantityAvailable} free`,
                detail: `Available ${row.quantityAvailable} · reserved ${row.quantityReserved ?? 0} · resource ${row.resourceId} · ${row.id}`,
              }))} />
              <div className="flex flex-wrap gap-2">
                {(inventory.data ?? []).map((row) => (
                  <button key={row.id} type="button" className={buttonClass} onClick={() => receive(row.id)}>Receive into {row.id.slice(0, 8)}</button>
                ))}
              </div>
            </AsyncNotice>
          </Panel>
          <Panel title="Reserve and allocate">
            <form onSubmit={reserve} className="grid gap-3 md:grid-cols-4">
              <Field label="Inventory id"><input className={inputClass} value={reserveForm.inventoryId} onChange={(event) => setReserveForm({ ...reserveForm, inventoryId: event.target.value })} required /></Field>
              <Field label="Victim request id"><input className={inputClass} value={reserveForm.victimRequestId} onChange={(event) => setReserveForm({ ...reserveForm, victimRequestId: event.target.value })} required /></Field>
              <Field label="Quantity"><input className={inputClass} type="number" min={1} value={reserveForm.quantity} onChange={(event) => setReserveForm({ ...reserveForm, quantity: event.target.value })} required /></Field>
              <button className={`${buttonClass} self-end`} type="submit">Reserve</button>
            </form>
            <button type="button" className={buttonClass} onClick={allocate}>Allocate a reservation</button>
            <p className="text-xs text-slate-500">Reservation and allocation run only after a person submits this form. Advice on the decision screen does not call these actions.</p>
          </Panel>
          <StockDesk inventory={inventory.data ?? []} />
        </>
      )}
    </div>
  );
}
