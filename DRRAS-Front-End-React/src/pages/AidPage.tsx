import { useState, type FormEvent } from "react";
import HandoverDesk, { type HeldStock } from "../components/aid/HandoverDesk";
import { AsyncNotice, buttonClass, DetailCard, EnumSelect, Feedback, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList, SectionTabs } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { api } from "../lib/api";
import { aidPackageType, label } from "../lib/catalog";
import { rowsOf } from "../lib/records";
import { useSectionTab } from "../lib/sectionTab";
import { useFeedback } from "../lib/useFeedback";
import { useQuery } from "../lib/useQuery";

type PackageRow = { id: string; name: string; type: string; description?: string };
type Item = { id: string; quantity: number; aidPackageId: string; resourceId: string; packageName?: string; resourceName?: string; resourceUnit?: string };
type Resource = { id: string; name: string; unit: string };
type Request = { id: string; emergencyType: string; status: string; priorityLevel?: string; numberOfPeople: number };
type Distribution = { id: string; status: string; packageCount: number; heldStock?: HeldStock[] };
type Line = { id: string; resourceName?: string; plannedQuantity: number; deliveredQuantity: number; returnedQuantity: number; writtenOffQuantity: number; reason?: string };
type EventRow = { id: string; eventType: string; message?: string; acknowledgement?: string; createdAt?: string };

const aidTabs = ["packages", "contents", "priority", "accountability"] as const;

export default function AidPage() {
  const [tab, setTab] = useSectionTab(aidTabs, "packages");
  const packages = useQuery<PackageRow[]>("/api/v1/aid-packages");
  const items = useQuery<Item[]>("/api/v1/aid-package-items");
  const resources = useQuery<Resource[]>("/api/v1/resources");
  const candidates = useQuery<Request[]>("/api/v1/aid-distributions/candidates");
  const distributions = useQuery<Distribution[]>("/api/v1/aid-distributions");
  const feedback = useFeedback();
  const [pack, setPack] = useState({ name: "", type: "FOOD", description: "" });
  const [editingPackageId, setEditingPackageId] = useState("");
  const [item, setItem] = useState({ aidPackageId: "", resourceId: "", quantity: "1" });
  const [editingItemId, setEditingItemId] = useState("");
  const [distributionId, setDistributionId] = useState("");
  const [lines, setLines] = useState<Line[] | null>(null);
  const [events, setEvents] = useState<EventRow[] | null>(null);

  async function createPackage(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      if (editingPackageId) {
        await api(`/api/v1/aid-packages/${editingPackageId}`, { method: "PUT", body: JSON.stringify(pack) });
        packages.reload();
        return "Aid package updated.";
      }
      await api("/api/v1/aid-packages", { method: "POST", body: JSON.stringify(pack) });
      packages.reload();
      return "Aid package recorded. Add its contents before a distribution can reserve them.";
    });
  }

  async function createItem(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      if (editingItemId) {
        await api(`/api/v1/aid-package-items/${editingItemId}`, {
          method: "PUT",
          body: JSON.stringify({ ...item, quantity: Number(item.quantity) }),
        });
        items.reload();
        return "Package item updated.";
      }
      await api("/api/v1/aid-package-items", {
        method: "POST",
        body: JSON.stringify({ ...item, quantity: Number(item.quantity) }),
      });
      items.reload();
      return "Package item recorded.";
    });
  }

  async function loadDistribution(path: "lines" | "events") {
    await feedback.run(async () => {
      if (path === "lines") {
        setLines(await api<Line[]>(`/api/v1/aid-distributions/${distributionId}/lines`));
        return "Distribution lines loaded. They describe planned and handed-over quantities.";
      }
      setEvents(await api<EventRow[]>(`/api/v1/aid-distributions/${distributionId}/events`));
      return "Distribution history loaded.";
    });
  }

  return (
    <PageLayout>
      <SectionTabs
        label="Aid sections"
        value={tab}
        onChange={setTab}
        tabs={[
          { id: "packages", label: "Packages" },
          { id: "contents", label: "Contents" },
          { id: "priority", label: "Priority" },
          { id: "accountability", label: "Accountability" },
        ]}
      />
      <Feedback message={feedback.message} error={feedback.error} />
      {tab === "packages" && (
      <Panel title="Aid packages">
        <p className="text-sm text-slate-500">Packages describe what a distribution will try to reserve. Creating a package does not move stock.</p>
        <form onSubmit={createPackage} className="grid gap-3 md:grid-cols-3">
          <Field label="Name"><input className={inputClass} value={pack.name} required onChange={(event) => setPack({ ...pack, name: event.target.value })} /></Field>
          <Field label="Type">
            <EnumSelect value={pack.type} values={aidPackageType} onChange={(type) => setPack({ ...pack, type })} />
          </Field>
          <Field label="Description"><input className={inputClass} value={pack.description} onChange={(event) => setPack({ ...pack, description: event.target.value })} /></Field>
          <button className={buttonClass} type="submit" disabled={feedback.pending}>{editingPackageId ? "Update package" : "Save package"}</button>
          {editingPackageId && <button type="button" className={quietButtonClass} onClick={() => { setEditingPackageId(""); setPack({ name: "", type: "FOOD", description: "" }); }}>New package</button>}
        </form>
        <AsyncNotice loading={packages.loading} error={packages.error} empty={rowsOf(packages.data).length === 0} emptyText="No aid packages are recorded." onRetry={packages.reload}>
          <RecordList
            selectedId={editingPackageId}
            onSelect={(id) => {
              const row = rowsOf(packages.data).find((item) => item.id === id);
              if (row) {
                setEditingPackageId(row.id);
                setPack({ name: row.name, type: row.type, description: row.description ?? "" });
                setItem((current) => ({ ...current, aidPackageId: row.id }));
              }
            }}
            rows={rowsOf(packages.data).map((row) => ({
              id: row.id,
              title: row.name,
              detail: row.type,
              columns: [
                { label: "Name", value: row.name },
                { label: "Type", value: label(row.type) },
                { label: "Description", value: row.description || "-" },
                { label: "Id", value: row.id },
              ],
            }))}
          />
        </AsyncNotice>
      </Panel>
      )}
      {tab === "contents" && (
      <Panel title="Package contents">
        <p className="text-sm text-slate-500">Each resource belongs to a package once. Select a line to change its quantity, or add a resource that is not already in the package.</p>
        <form onSubmit={createItem} className="grid gap-3 md:grid-cols-3">
          <IdSelect
            label="Package"
            value={item.aidPackageId}
            onChange={(value) => { setEditingItemId(""); setItem({ ...item, aidPackageId: value }); }}
            options={rowsOf(packages.data).map((row) => ({ id: row.id, label: `${row.name} · ${row.type}` }))}
          />
          <IdSelect
            label="Resource"
            value={item.resourceId}
            onChange={(value) => setItem({ ...item, resourceId: value })}
            options={rowsOf(resources.data).map((row) => ({ id: row.id, label: `${row.name} · ${row.unit}` }))}
          />
          <Field label="Quantity"><input className={inputClass} type="number" min={1} value={item.quantity} onChange={(event) => setItem({ ...item, quantity: event.target.value })} required /></Field>
          <button className={buttonClass} type="submit" disabled={feedback.pending}>{editingItemId ? "Update item" : "Add item"}</button>
          {editingItemId && <button type="button" className={quietButtonClass} onClick={() => { setEditingItemId(""); setItem({ aidPackageId: item.aidPackageId, resourceId: "", quantity: "1" }); }}>New item</button>}
        </form>
        {item.aidPackageId && (
          <DetailCard
            title="Selected package"
            rows={[
              { label: "Name", value: rowsOf(packages.data).find((row) => row.id === item.aidPackageId)?.name || "-" },
              { label: "Type", value: rowsOf(packages.data).find((row) => row.id === item.aidPackageId)?.type || "-" },
              { label: "Description", value: rowsOf(packages.data).find((row) => row.id === item.aidPackageId)?.description || "-" },
              {
                label: "Contents",
                value: rowsOf(items.data).filter((row) => row.aidPackageId === item.aidPackageId).map((row) => {
                  const resource = rowsOf(resources.data).find((entry) => entry.id === row.resourceId);
                  const name = row.resourceName || resource?.name || row.resourceId;
                  const unit = row.resourceUnit || resource?.unit || "";
                  return `${row.quantity} ${name}${unit ? ` ${unit}` : ""}`;
                }).join(", ") || "No resources in this package yet.",
              },
            ]}
          />
        )}
        {item.resourceId && (
          <DetailCard
            title="Selected resource"
            rows={[
              { label: "Name", value: rowsOf(resources.data).find((row) => row.id === item.resourceId)?.name || "-" },
              { label: "Unit", value: rowsOf(resources.data).find((row) => row.id === item.resourceId)?.unit || "-" },
              { label: "Quantity in package", value: item.quantity },
            ]}
          />
        )}
        <AsyncNotice loading={items.loading} error={items.error} empty={rowsOf(items.data).length === 0} emptyText="No package items are recorded." onRetry={items.reload}>
          <RecordList
            selectedId={editingItemId}
            onSelect={(id) => {
              const row = rowsOf(items.data).find((entry) => entry.id === id);
              if (row) {
                setEditingItemId(row.id);
                setItem({ aidPackageId: row.aidPackageId, resourceId: row.resourceId, quantity: String(row.quantity) });
              }
            }}
            rows={rowsOf(items.data).map((row) => {
              const resource = rowsOf(resources.data).find((entry) => entry.id === row.resourceId);
              const pack = rowsOf(packages.data).find((entry) => entry.id === row.aidPackageId);
              return {
                id: row.id,
                title: row.resourceName || resource?.name || "Resource",
                detail: row.packageName || pack?.name || row.aidPackageId,
                columns: [
                  { label: "Package", value: row.packageName || pack?.name || row.aidPackageId },
                  { label: "Resource", value: row.resourceName || resource?.name || row.resourceId },
                  { label: "Unit", value: row.resourceUnit || resource?.unit || "-" },
                  { label: "Quantity", value: String(row.quantity) },
                  { label: "Id", value: row.id },
                ],
              };
            })}
          />
        </AsyncNotice>
      </Panel>
      )}
      {tab === "priority" && (
      <Panel title="Priority candidates">
        <p className="text-sm text-slate-500">These open requests are ordered for a person to choose. Selecting one here does not create a distribution.</p>
        <AsyncNotice loading={candidates.loading} error={candidates.error} empty={rowsOf(candidates.data).length === 0} emptyText="No priority candidates are available." onRetry={candidates.reload}>
          <RecordList rows={rowsOf(candidates.data).map((row) => ({
            id: row.id,
            title: `${label(row.priorityLevel) === "-" ? "Unscored" : label(row.priorityLevel)} · ${label(row.emergencyType)} · ${label(row.status)}`,
            detail: `${row.numberOfPeople} people`,
            columns: [
              { label: "Priority", value: row.priorityLevel ? label(row.priorityLevel) : "Unscored" },
              { label: "Type", value: label(row.emergencyType) },
              { label: "Status", value: label(row.status) },
              { label: "People", value: String(row.numberOfPeople) },
              { label: "Id", value: row.id },
            ],
          }))} />
        </AsyncNotice>
      </Panel>
      )}
      {tab === "accountability" && (
      <Panel title="Distribution accountability">
        <div className="grid gap-3 md:grid-cols-[1fr_auto_auto] md:items-end">
          <IdSelect
            label="Distribution"
            value={distributionId}
            onChange={setDistributionId}
            options={rowsOf(distributions.data).map((row) => ({ id: row.id, label: `${label(row.status)} · ${row.packageCount} ${row.packageCount === 1 ? "package" : "packages"}` }))}
          />
          <button type="button" className={quietButtonClass} disabled={!distributionId} onClick={() => loadDistribution("lines")}>Lines</button>
          <button type="button" className={quietButtonClass} disabled={!distributionId} onClick={() => loadDistribution("events")}>History</button>
        </div>
        {lines && (
          <RecordList rows={lines.map((line) => ({
            id: line.id,
            title: line.resourceName || "Resource",
            detail: `Planned ${line.plannedQuantity} · delivered ${line.deliveredQuantity} · returned ${line.returnedQuantity} · written off ${line.writtenOffQuantity}`,
            columns: [
              { label: "Resource", value: line.resourceName || "Resource" },
              { label: "Planned", value: String(line.plannedQuantity) },
              { label: "Delivered", value: String(line.deliveredQuantity) },
              { label: "Returned", value: String(line.returnedQuantity) },
              { label: "Written off", value: String(line.writtenOffQuantity) },
              { label: "Reason", value: label(line.reason) },
            ],
          }))} />
        )}
        {lines && lines.length === 0 && <p className="text-sm text-slate-500">This distribution has no lines yet.</p>}
        {events && (
          <RecordList rows={events.map((event) => ({
            id: event.id,
            title: label(event.eventType),
            detail: `${event.message ?? ""} ${event.createdAt ?? ""}`.trim(),
            columns: [
              { label: "Event", value: label(event.eventType) },
              { label: "Acknowledgement", value: label(event.acknowledgement) },
              { label: "Detail", value: event.message || "-" },
              { label: "When", value: event.createdAt || "-" },
            ],
          }))} />
        )}
        {rowsOf(distributions.data).find((row) => row.id === distributionId)?.status === "DELIVERED" && (
          <HandoverDesk
            key={distributionId}
            distributionId={distributionId}
            holds={rowsOf(distributions.data).find((row) => row.id === distributionId)?.heldStock ?? []}
            onDone={(status) => {
              feedback.run(async () => {
                distributions.reload();
                return `Distribution is ${label(status)}.`;
              });
            }}
          />
        )}
        {events && events.length === 0 && <p className="text-sm text-slate-500">No history is recorded for this distribution.</p>}
      </Panel>
      )}
    </PageLayout>
  );
}
