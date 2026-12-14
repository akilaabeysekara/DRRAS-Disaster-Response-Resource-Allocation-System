import { useState } from "react";
import { ActionRow, AsyncNotice, buttonClass, DetailCard, Feedback, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList } from "../ui/FormBits";
import { api } from "../../lib/api";
import { rowsOf } from "../../lib/records";
import { useFeedback } from "../../lib/useFeedback";
import { useQuery } from "../../lib/useQuery";

type PackageRow = { id: string; name: string; type: string; description?: string };
type Item = { id: string; quantity: number; aidPackageId: string; resourceId: string; resourceName?: string; resourceUnit?: string; packageName?: string };
type Resource = { id: string; name: string; unit: string };
type Team = { id: string; teamName: string; organization: string; phone: string; teamType: string; available?: boolean; capacity: number };
type Mission = { id: string; status: string; rescueTeamId: string };
type Assignment = {
  id: string;
  status: string;
  packageCount: number;
  aidPackageId: string;
  packageName?: string;
  packageType?: string;
  rescueTeamId: string;
  teamName?: string;
  organization?: string;
  phone?: string;
  teamType?: string;
  capacity?: number;
};

const activeMission = (status: string) => status === "PENDING" || status === "IN_PROGRESS";

export default function PackageTeamReserve() {
  const feedback = useFeedback();
  const packages = useQuery<PackageRow[]>("/api/v1/aid-packages");
  const items = useQuery<Item[]>("/api/v1/aid-package-items");
  const resources = useQuery<Resource[]>("/api/v1/resources");
  const teams = useQuery<Team[]>("/api/v1/rescue-teams");
  const missions = useQuery<Mission[]>("/api/v1/rescue-missions");
  const assignments = useQuery<Assignment[]>("/api/v1/team-package-assignments");
  const [packageId, setPackageId] = useState("");
  const [teamId, setTeamId] = useState("");
  const [packageCount, setPackageCount] = useState("1");

  const pack = rowsOf(packages.data).find((row) => row.id === packageId);
  const contents = rowsOf(items.data).filter((row) => row.aidPackageId === packageId);
  const carrying = new Set(rowsOf(assignments.data).filter((row) => row.status === "ASSIGNED").map((row) => row.rescueTeamId));
  const onTask = new Set(rowsOf(missions.data).filter((row) => activeMission(row.status)).map((row) => row.rescueTeamId));
  const freeTeams = rowsOf(teams.data).filter((row) => row.available !== false && !carrying.has(row.id));
  const team = freeTeams.find((row) => row.id === teamId);

  function resourceLabel(item: Item): string {
    if (item.resourceName) {
      return `${item.resourceName}${item.resourceUnit ? ` (${item.resourceUnit})` : ""}`;
    }
    const resource = rowsOf(resources.data).find((row) => row.id === item.resourceId);
    return resource ? `${resource.name} (${resource.unit})` : item.resourceId;
  }

  async function assign() {
    if (!packageId || !teamId) {
      return;
    }
    await feedback.run(async () => {
      const created = await api<Assignment>("/api/v1/team-package-assignments", {
        method: "POST",
        body: JSON.stringify({
          aidPackageId: packageId,
          rescueTeamId: teamId,
          packageCount: Number(packageCount),
        }),
      });
      setTeamId("");
      assignments.reload();
      return `${created.teamName ?? "Response team"} is carrying ${created.packageCount} ${created.packageName ?? "package"}. Another package waits until this one is completed or cancelled.`;
    });
  }

  async function closeAssignment(row: Assignment, status: "COMPLETED" | "CANCELLED") {
    await feedback.run(async () => {
      await api(`/api/v1/team-package-assignments/${row.id}`, {
        method: "PUT",
        body: JSON.stringify({
          status,
          aidPackageId: row.aidPackageId,
          rescueTeamId: row.rescueTeamId,
          packageCount: row.packageCount,
        }),
      });
      assignments.reload();
      return status === "COMPLETED"
        ? `${row.teamName ?? "Response team"} completed the package and can take another.`
        : `${row.teamName ?? "Response team"} was released from the package.`;
    });
  }

  const loading = packages.loading || items.loading || teams.loading || assignments.loading;
  const error = packages.error || items.error || teams.error || assignments.error;

  return (
    <Panel title="Reserve a package for a team">
      <p className="text-sm text-slate-500">
        This assigns an aid package to one response team. A team that already carries a package cannot take another until that assignment is completed or cancelled. Package contents are set on the Aid page.
      </p>
      <Feedback message={feedback.message} error={feedback.error} />
      <form
        className="grid gap-4 lg:grid-cols-2"
        onSubmit={(event) => {
          event.preventDefault();
          void assign();
        }}
      >
        <IdSelect
          label="Aid package"
          value={packageId}
          onChange={setPackageId}
          options={rowsOf(packages.data).map((row) => ({ id: row.id, label: `${row.name} · ${row.type}` }))}
        />
        <IdSelect
          label="Response team"
          value={teamId}
          onChange={setTeamId}
          options={freeTeams.map((row) => ({
            id: row.id,
            label: `${row.teamName} · ${row.teamType} · ${row.capacity} people${onTask.has(row.id) ? " · on a request" : ""}`,
          }))}
        />
        <Field label="Packages">
          <input className={inputClass} type="number" min={1} value={packageCount} onChange={(event) => setPackageCount(event.target.value)} required />
        </Field>
        <button className={`${buttonClass} self-end`} type="submit" disabled={feedback.pending || !packageId || !teamId || contents.length === 0}>Assign package</button>
      </form>
      {pack && (
        <DetailCard
          title="Selected package"
          rows={[
            { label: "Name", value: pack.name },
            { label: "Type", value: pack.type },
            { label: "Description", value: pack.description || "—" },
            { label: "Contents", value: contents.length === 0 ? "No resources yet. Add them on the Aid contents tab." : contents.map((item) => `${item.quantity} ${resourceLabel(item)}`).join(", ") },
          ]}
        />
      )}
      {team && (
        <DetailCard
          title="Selected team"
          rows={[
            { label: "Team", value: team.teamName },
            { label: "Organization", value: team.organization },
            { label: "Phone", value: team.phone },
            { label: "Type", value: team.teamType },
            { label: "Capacity", value: String(team.capacity) },
            { label: "Request task", value: onTask.has(team.id) ? "On a victim request" : "No open request" },
            { label: "Package", value: carrying.has(team.id) ? "Already carrying one" : "Free" },
          ]}
        />
      )}
      {error && <p className="text-sm text-red-600">{error}</p>}
      <AsyncNotice
        loading={loading}
        error=""
        empty={rowsOf(assignments.data).length === 0}
        emptyText="No aid package is assigned to a response team."
        onRetry={() => { packages.reload(); items.reload(); teams.reload(); missions.reload(); assignments.reload(); }}
      >
        <RecordList
          rows={rowsOf(assignments.data).map((row) => ({
            id: row.id,
            title: row.teamName || row.rescueTeamId,
            detail: row.status,
            columns: [
              { label: "Team", value: row.teamName || row.rescueTeamId },
              { label: "Organization", value: row.organization || "—" },
              { label: "Phone", value: row.phone || "—" },
              { label: "Package", value: row.packageName || row.aidPackageId },
              { label: "Count", value: String(row.packageCount) },
              { label: "Status", value: row.status },
            ],
          }))}
        />
        <div className="space-y-2">
          {rowsOf(assignments.data).filter((row) => row.status === "ASSIGNED").map((row) => (
            <ActionRow key={row.id} label={row.teamName || "Team"} detail={row.packageName || row.status}>
              <button type="button" className={buttonClass} disabled={feedback.pending} aria-label={`Complete ${row.teamName || "team"}`} onClick={() => closeAssignment(row, "COMPLETED")}>Complete</button>
              <button type="button" className={quietButtonClass} disabled={feedback.pending} aria-label={`Cancel ${row.teamName || "team"}`} onClick={() => closeAssignment(row, "CANCELLED")}>Cancel</button>
            </ActionRow>
          ))}
        </div>
      </AsyncNotice>
    </Panel>
  );
}
