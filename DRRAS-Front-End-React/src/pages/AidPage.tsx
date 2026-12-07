import { useState, type FormEvent } from "react";
import { AsyncNotice, buttonClass, Feedback, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList } from "../components/ui/FormBits";
import { api } from "../lib/api";
import { rowsOf } from "../lib/records";
import { useFeedback } from "../lib/useFeedback";
import { useQuery } from "../lib/useQuery";

type PackageRow = { id: string; name: string; type: string; description?: string };
type Item = { id: string; quantity: number; aidPackageId: string; resourceId: string };
type Resource = { id: string; name: string; unit: string };
type Request = { id: string; emergencyType: string; status: string; priorityLevel?: string; numberOfPeople: number };
type Distribution = { id: string; status: string; packageCount: number };
type Line = { id: string; resourceName?: string; plannedQuantity: number; deliveredQuantity: number; returnedQuantity: number; writtenOffQuantity: number };
type EventRow = { id: string; eventType: string; message?: string; createdAt?: string };

const packageTypes = ["FOOD", "WATER", "MEDICINE_KIT", "CLOTHES", "SHELTER_SUPPLIES", "HYGIENE_KIT", "FIRST_AID_KIT", "BLANKETS", "EMERGENCY_KIT", "OTHER"];

export default function AidPage() {
  const packages = useQuery<PackageRow[]>("/api/v1/aid-packages");
  const items = useQuery<Item[]>("/api/v1/aid-package-items");
  const resources = useQuery<Resource[]>("/api/v1/resources");
  const candidates = useQuery<Request[]>("/api/v1/aid-distributions/candidates");
  const distributions = useQuery<Distribution[]>("/api/v1/aid-distributions");
  const feedback = useFeedback();
  const [pack, setPack] = useState({ name: "", type: "FOOD", description: "" });
  const [item, setItem] = useState({ aidPackageId: "", resourceId: "", quantity: "1" });
  const [distributionId, setDistributionId] = useState("");
  const [lines, setLines] = useState<Line[] | null>(null);
  const [events, setEvents] = useState<EventRow[] | null>(null);

  async function createPackage(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
      await api("/api/v1/aid-packages", { method: "POST", body: JSON.stringify(pack) });
      packages.reload();
      return "Aid package recorded. Add its contents before a distribution can reserve them.";
    });
  }

  async function createItem(event: FormEvent) {
    event.preventDefault();
    await feedback.run(async () => {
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
    <div className="space-y-6">
      <Panel title="Aid packages">
        <p className="text-sm text-slate-500">Packages describe what a distribution will try to reserve. Creating a package does not move stock.</p>
        <Feedback message={feedback.message} error={feedback.error} />
        <form onSubmit={createPackage} className="grid gap-3 md:grid-cols-3">
          <Field label="Name"><input className={inputClass} value={pack.name} required onChange={(event) => setPack({ ...pack, name: event.target.value })} /></Field>
          <Field label="Type">
            <select className={inputClass} value={pack.type} onChange={(event) => setPack({ ...pack, type: event.target.value })}>
              {packageTypes.map((type) => <option key={type}>{type}</option>)}
            </select>
          </Field>
          <Field label="Description"><input className={inputClass} value={pack.description} onChange={(event) => setPack({ ...pack, description: event.target.value })} /></Field>
          <button className={buttonClass} type="submit" disabled={feedback.pending}>Save package</button>
        </form>
        <AsyncNotice loading={packages.loading} error={packages.error} empty={rowsOf(packages.data).length === 0} emptyText="No aid packages are recorded." onRetry={packages.reload}>
          <RecordList rows={rowsOf(packages.data).map((row) => ({ id: row.id, title: `${row.name} · ${row.type}`, detail: row.description || row.id }))} />
        </AsyncNotice>
      </Panel>
      <Panel title="Package contents">
        <form onSubmit={createItem} className="grid gap-3 md:grid-cols-3">
          <IdSelect label="Package" value={item.aidPackageId} onChange={(value) => setItem({ ...item, aidPackageId: value })} options={rowsOf(packages.data).map((row) => ({ id: row.id, label: row.name }))} />
          <IdSelect label="Resource" value={item.resourceId} onChange={(value) => setItem({ ...item, resourceId: value })} options={rowsOf(resources.data).map((row) => ({ id: row.id, label: `${row.name} · ${row.unit}` }))} />
          <Field label="Quantity"><input className={inputClass} type="number" min={1} value={item.quantity} onChange={(event) => setItem({ ...item, quantity: event.target.value })} required /></Field>
          <button className={buttonClass} type="submit" disabled={feedback.pending}>Add item</button>
        </form>
        <AsyncNotice loading={items.loading} error={items.error} empty={rowsOf(items.data).length === 0} emptyText="No package items are recorded." onRetry={items.reload}>
          <RecordList rows={rowsOf(items.data).map((row) => ({
            id: row.id,
            title: `${row.quantity} units`,
            detail: `Package ${row.aidPackageId} · resource ${row.resourceId}`,
          }))} />
        </AsyncNotice>
      </Panel>
      <Panel title="Priority candidates">
        <p className="text-sm text-slate-500">These open requests are ordered for a person to choose. Selecting one here does not create a distribution.</p>
        <AsyncNotice loading={candidates.loading} error={candidates.error} empty={rowsOf(candidates.data).length === 0} emptyText="No priority candidates are available." onRetry={candidates.reload}>
          <RecordList rows={rowsOf(candidates.data).map((row) => ({
            id: row.id,
            title: `${row.priorityLevel ?? "unscored"} · ${row.emergencyType} · ${row.status}`,
            detail: `${row.numberOfPeople} people · ${row.id}`,
          }))} />
        </AsyncNotice>
      </Panel>
      <Panel title="Distribution accountability">
        <div className="grid gap-3 md:grid-cols-[1fr_auto_auto] md:items-end">
          <IdSelect
            label="Distribution"
            value={distributionId}
            onChange={setDistributionId}
            options={rowsOf(distributions.data).map((row) => ({ id: row.id, label: `${row.status} · ${row.packageCount} packages` }))}
          />
          <button type="button" className={quietButtonClass} disabled={!distributionId} onClick={() => loadDistribution("lines")}>Lines</button>
          <button type="button" className={quietButtonClass} disabled={!distributionId} onClick={() => loadDistribution("events")}>History</button>
        </div>
        {lines && (
          <RecordList rows={lines.map((line) => ({
            id: line.id,
            title: line.resourceName || "Resource",
            detail: `Planned ${line.plannedQuantity} · delivered ${line.deliveredQuantity} · returned ${line.returnedQuantity} · written off ${line.writtenOffQuantity}`,
          }))} />
        )}
        {lines && lines.length === 0 && <p className="text-sm text-slate-500">This distribution has no lines yet.</p>}
        {events && (
          <RecordList rows={events.map((event) => ({
            id: event.id,
            title: event.eventType,
            detail: `${event.message ?? ""} ${event.createdAt ?? ""}`.trim(),
          }))} />
        )}
        {events && events.length === 0 && <p className="text-sm text-slate-500">No history is recorded for this distribution.</p>}
      </Panel>
    </div>
  );
}
