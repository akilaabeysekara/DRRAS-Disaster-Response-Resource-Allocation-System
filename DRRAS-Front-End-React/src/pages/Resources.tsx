import { useState, type FormEvent } from "react";
import { useSearchParams } from "react-router-dom";
import StockDesk from "../components/resources/StockDesk";
import StockHolds from "../components/resources/StockHolds";
import PackageTeamReserve from "../components/resources/PackageTeamReserve";
import { AsyncNotice, buttonClass, EnumSelect, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList, SectionTabs, successTextClass, TableActionButton, TableActions } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { useAuth } from "../context/AuthContext";
import { useAnnounce } from "../lib/alerts";
import { api } from "../lib/api";
import { label, resourceType } from "../lib/catalog";
import { isStaff } from "../lib/roles";
import { districts, provinces } from "../lib/districts";
import { useSectionTab } from "../lib/sectionTab";
import { useQuery } from "../lib/useQuery";

type Resource = { id: string; name: string; unit: string; type: string };
type Inventory = { id: string; quantityAvailable: number; quantityReserved?: number; quantityFree?: number; resourceId: string };

const resourceTabs = ["catalogue", "stock", "holds", "reserve", "movements"] as const;

export default function Resources() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const [tab, setTab] = useSectionTab(resourceTabs, "catalogue");
  const [params] = useSearchParams();
  const focusedInventoryId = params.get("id") ?? "";
  const resources = useQuery<Resource[]>(staff ? "/api/v1/resources" : null);
  const inventory = useQuery<Inventory[]>(staff ? "/api/v1/inventory" : null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  useAnnounce(error, message);
  const [resourceForm, setResourceForm] = useState({ name: "", unit: "units", type: "FOOD" });
  const [editingResourceId, setEditingResourceId] = useState("");
  const [stockForm, setStockForm] = useState({
    resourceId: "",
    quantity: "1",
    latitude: "",
    longitude: "",
    address: "",
    district: "",
    province: "",
  });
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
      if (editingResourceId) {
        await api(`/api/v1/resources/${editingResourceId}`, { method: "PUT", body: JSON.stringify(resourceForm) });
        setMessage("Resource updated.");
      } else {
        await api("/api/v1/resources", { method: "POST", body: JSON.stringify(resourceForm) });
        setMessage("Resource catalogue updated.");
      }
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

  return (
    <PageLayout>
      {staff && (
        <>
          <SectionTabs
            label="Resource sections"
            value={tab}
            onChange={setTab}
            tabs={[
              { id: "catalogue", label: "Catalogue" },
              { id: "stock", label: "Stock" },
              { id: "holds", label: "Holds" },
              { id: "reserve", label: "Team kits" },
              { id: "movements", label: "Movements" },
            ]}
          />
          {(error || message) && (
            <Panel title="Resources and inventory">
              {error && <p className="text-sm text-red-600">{error}</p>}
              {message && <p className={successTextClass}>{message}</p>}
            </Panel>
          )}
          {tab === "catalogue" && (
          <Panel title="Catalogue">
            <form onSubmit={createResource} className="grid gap-3 md:grid-cols-4">
              <Field label="Name"><input className={inputClass} value={resourceForm.name} onChange={(event) => setResourceForm({ ...resourceForm, name: event.target.value })} required /></Field>
              <Field label="Unit"><input className={inputClass} value={resourceForm.unit} onChange={(event) => setResourceForm({ ...resourceForm, unit: event.target.value })} required /></Field>
              <Field label="Type">
                <EnumSelect value={resourceForm.type} values={resourceType} onChange={(type) => setResourceForm({ ...resourceForm, type })} />
              </Field>
              <button className={`${buttonClass} self-end`} type="submit">{editingResourceId ? "Update resource" : "Add resource"}</button>
              {editingResourceId && <button type="button" className={quietButtonClass} onClick={() => { setEditingResourceId(""); setResourceForm({ name: "", unit: "units", type: "FOOD" }); }}>New resource</button>}
            </form>
            <AsyncNotice loading={resources.loading} error={resources.error} empty={(resources.data ?? []).length === 0} emptyText="No resources are catalogued.">
              <RecordList
                selectedId={editingResourceId}
                onSelect={(id) => {
                  const row = (resources.data ?? []).find((item) => item.id === id);
                  if (row) {
                    setEditingResourceId(row.id);
                    setResourceForm({ name: row.name, unit: row.unit, type: row.type });
                    setStockForm((current) => ({ ...current, resourceId: row.id }));
                  }
                }}
                rows={(resources.data ?? []).map((row) => ({
                  id: row.id,
                  title: row.name,
                  detail: `${row.type} · ${row.unit}`,
                  columns: [
                    { label: "Name", value: row.name },
                    { label: "Type", value: label(row.type) },
                    { label: "Unit", value: row.unit },
                    { label: "Id", value: row.id },
                  ],
                }))}
              />
            </AsyncNotice>
          </Panel>
          )}
          {tab === "stock" && (
          <Panel title="Located stock">
            <form onSubmit={createStock} className="grid gap-3 md:grid-cols-3">
              <IdSelect label="Resource" value={stockForm.resourceId} onChange={(id) => { const row = (resources.data ?? []).find((item) => item.id === id); setStockForm({ ...stockForm, resourceId: id }); if (row) { setResourceForm({ name: row.name, unit: row.unit, type: row.type }); setEditingResourceId(row.id); } }} options={(resources.data ?? []).map((row) => ({ id: row.id, label: row.name, fields: [{ label: "Id", value: row.id }, { label: "Name", value: row.name }, { label: "Unit", value: row.unit }, { label: "Type", value: row.type }] }))} />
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
              <RecordList
                selectedId={focusedInventoryId}
                onSelect={(id) => {
                  const row = (inventory.data ?? []).find((item) => item.id === id);
                  if (row) {
                    setStockForm((current) => ({ ...current, resourceId: row.resourceId, quantity: String(row.quantityAvailable) }));
                  }
                }}
                rows={(inventory.data ?? []).map((row) => {
                  const resourceName = (resources.data ?? []).find((item) => item.id === row.resourceId)?.name ?? row.resourceId;
                  return {
                    id: row.id,
                    title: `${row.quantityFree ?? row.quantityAvailable} free`,
                    detail: row.resourceId,
                    columns: [
                      { label: "Resource", value: resourceName },
                      { label: "Free", value: String(row.quantityFree ?? row.quantityAvailable) },
                      { label: "Available", value: String(row.quantityAvailable) },
                      { label: "Reserved", value: String(row.quantityReserved ?? 0) },
                      { label: "Resource id", value: row.resourceId },
                      { label: "Id", value: row.id },
                    ],
                    actions: (
                      <TableActions>
                        <TableActionButton action="Receive" onClick={() => receive(row.id)} />
                      </TableActions>
                    ),
                  };
                })}
              />
            </AsyncNotice>
          </Panel>
          )}
          {tab === "holds" && (
            <StockHolds inventory={inventory.data ?? []} resources={resources.data ?? []} onChanged={inventory.reload} />
          )}
          {tab === "reserve" && <PackageTeamReserve />}
          <div className={tab === "movements" ? undefined : "hidden"}>
            <StockDesk inventory={inventory.data ?? []} />
          </div>
        </>
      )}
      {!staff && (
        <Panel title="Resources and inventory">
          <p className="text-sm text-slate-500">Inventory locations and quantities are visible to officers and administrators. The map shows the same locations.</p>
        </Panel>
      )}
    </PageLayout>
  );
}
