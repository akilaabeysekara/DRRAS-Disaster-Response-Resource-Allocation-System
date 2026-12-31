import { useState } from "react";
import { AsyncNotice, buttonClass, DetailCard, Feedback, Field, IdSelect, Panel, RecordList, TableActionButton, TableActions } from "../ui/FormBits";
import { api } from "../../lib/api";
import { label } from "../../lib/catalog";
import { rowsOf } from "../../lib/records";
import { useFeedback } from "../../lib/useFeedback";
import { useQuery } from "../../lib/useQuery";

type RequestRow = {
  id: string;
  emergencyType: string;
  assistanceType: string;
  description: string;
  numberOfPeople: number;
  condition: string;
  contactName?: string;
  contactNumber?: string;
  status: string;
  priorityLevel?: string;
  district?: string;
  province?: string;
};

type Team = {
  id: string;
  teamName: string;
  organization: string;
  phone: string;
  teamType: string;
  available?: boolean;
  capacity: number;
};

type Mission = {
  id: string;
  status: string;
  notes?: string;
  rescueTeamId: string;
  victimRequestId: string;
};

const openRequest = (status: string) => status === "PENDING" || status === "ASSIGNED" || status === "IN_PROGRESS";
const activeMission = (status: string) => status === "PENDING" || status === "IN_PROGRESS";

export default function RequestTeamAssign({ requests, onChanged }: { requests: RequestRow[]; onChanged: () => void }) {
  const feedback = useFeedback();
  const teams = useQuery<Team[]>("/api/v1/rescue-teams");
  const missions = useQuery<Mission[]>("/api/v1/rescue-missions");
  const [requestId, setRequestId] = useState("");
  const [teamId, setTeamId] = useState("");
  const request = requests.find((row) => row.id === requestId);
  const available = useQuery<Team[]>(request && openRequest(request.status) ? `/api/v1/rescue-teams/available?victimRequestId=${request.id}` : null);
  const mission = rowsOf(missions.data).find((row) => row.victimRequestId === requestId && activeMission(row.status));
  const missionTeam = rowsOf(teams.data).find((row) => row.id === mission?.rescueTeamId);
  const selectedTeam = rowsOf(available.data).find((row) => row.id === teamId);
  const busyTeamIds = new Set(rowsOf(missions.data).filter((row) => activeMission(row.status)).map((row) => row.rescueTeamId));

  async function assign() {
    if (!request || !teamId) {
      return;
    }
    await feedback.run(async () => {
      await api("/api/v1/rescue-missions", {
        method: "POST",
        body: JSON.stringify({
          status: "PENDING",
          rescueTeamId: teamId,
          victimRequestId: request.id,
          notes: "",
        }),
      });
      setTeamId("");
      missions.reload();
      available.reload();
      onChanged();
      return `${selectedTeam?.teamName ?? "Response team"} is assigned. The team stays on this request until the mission is completed or failed.`;
    });
  }

  async function advanceMission(row: Mission, next: string) {
    await feedback.run(async () => {
      await api(`/api/v1/rescue-missions/${row.id}`, {
        method: "PUT",
        body: JSON.stringify({
          status: next,
          notes: row.notes ?? "",
          rescueTeamId: row.rescueTeamId,
          victimRequestId: row.victimRequestId,
        }),
      });
      missions.reload();
      available.reload();
      onChanged();
      return next === "COMPLETED" || next === "FAILED"
        ? `Mission is ${next}. The response team can take another request.`
        : `Mission is ${next}.`;
    });
  }

  return (
    <Panel title="Assign a response team">
      <p className="text-sm text-slate-500">
        A team already on a task stays unavailable until that mission is completed or failed. The server also refuses a second open mission for the same request.
      </p>
      <Feedback message={feedback.message} error={feedback.error} />
      <AsyncNotice loading={teams.loading || missions.loading} error={teams.error || missions.error} empty={requests.length === 0} emptyText="No victim requests are recorded." onRetry={() => { teams.reload(); missions.reload(); onChanged(); }}>
        <RecordList
          selectedId={requestId}
          onSelect={(id) => { setRequestId(id); setTeamId(""); }}
          rows={requests.map((row) => {
            const rowMission = rowsOf(missions.data).find((item) => item.victimRequestId === row.id && activeMission(item.status));
            return {
              id: row.id,
              title: row.contactName || row.emergencyType,
              detail: row.status,
              columns: [
                { label: "Name", value: row.contactName || "-" },
                { label: "Phone", value: row.contactNumber || "-" },
                { label: "Emergency", value: label(row.emergencyType) },
                { label: "Assistance", value: label(row.assistanceType) },
                { label: "People", value: String(row.numberOfPeople) },
                { label: "Condition", value: label(row.condition) },
                { label: "Priority", value: row.priorityLevel ? label(row.priorityLevel) : "Unscored" },
                { label: "Status", value: label(row.status) },
                { label: "District", value: row.district || "-" },
                { label: "Province", value: row.province || "-" },
                { label: "Description", value: row.description || "-" },
                { label: "Id", value: row.id },
              ],
              actions: rowMission ? (
                <TableActions>
                  {rowMission.status === "PENDING" && <TableActionButton action="Start task" disabled={feedback.pending} onClick={() => { setRequestId(row.id); void advanceMission(rowMission, "IN_PROGRESS"); }} />}
                  {rowMission.status === "IN_PROGRESS" && <TableActionButton action="Complete task" disabled={feedback.pending} onClick={() => { setRequestId(row.id); void advanceMission(rowMission, "COMPLETED"); }} />}
                  <TableActionButton action="Release team" disabled={feedback.pending} onClick={() => { setRequestId(row.id); void advanceMission(rowMission, "FAILED"); }} />
                </TableActions>
              ) : undefined,
            };
          })}
        />
      </AsyncNotice>
      {request && (
        <DetailCard
          title="Selected request"
          rows={[
            { label: "Name", value: request.contactName || "-" },
            { label: "Phone", value: request.contactNumber || "-" },
            { label: "Emergency", value: request.emergencyType },
            { label: "Assistance", value: request.assistanceType },
            { label: "Condition", value: request.condition },
            { label: "People", value: String(request.numberOfPeople) },
            { label: "Status", value: request.status },
            { label: "Priority", value: request.priorityLevel || "unscored" },
            { label: "District", value: request.district || "-" },
            { label: "Province", value: request.province || "-" },
            { label: "Description", value: request.description || "-" },
          ]}
        />
      )}
      {request && mission && (
        <div className="space-y-3">
          <DetailCard
            title={`Assigned team · mission ${mission.status}`}
            rows={[
              { label: "Team", value: missionTeam?.teamName || mission.rescueTeamId },
              { label: "Organization", value: missionTeam?.organization || "-" },
              { label: "Phone", value: missionTeam?.phone || "-" },
              { label: "Type", value: missionTeam?.teamType || "-" },
              { label: "Capacity", value: missionTeam ? String(missionTeam.capacity) : "-" },
              { label: "Mission", value: mission.status },
            ]}
          />
          <p className="text-sm text-slate-500">This request already has a response team. Use the Action column to start, complete, or release the mission. Another team cannot be assigned until this mission is completed or failed.</p>
        </div>
      )}
      {request && !mission && openRequest(request.status) && (
        <div className="space-y-3">
          <IdSelect
            label="Available response team"
            value={teamId}
            onChange={setTeamId}
            options={rowsOf(available.data).map((row) => ({
              id: row.id,
              label: `${row.teamName} · ${row.teamType} · ${row.capacity} people`,
            }))}
          />
          {available.error && <p className="text-sm text-red-600">{available.error}</p>}
          {!available.loading && !available.error && rowsOf(available.data).length === 0 && (
            <p className="text-sm text-slate-500">No free team matches this assistance type and the number of people. Teams already on a task are excluded.</p>
          )}
          {selectedTeam && (
            <DetailCard
              title="Selected team"
              rows={[
                { label: "Team", value: selectedTeam.teamName },
                { label: "Organization", value: selectedTeam.organization },
                { label: "Phone", value: selectedTeam.phone },
                { label: "Type", value: selectedTeam.teamType },
                { label: "Capacity", value: String(selectedTeam.capacity) },
                { label: "On a task", value: busyTeamIds.has(selectedTeam.id) ? "Yes" : "No" },
              ]}
            />
          )}
          <button type="button" className={buttonClass} disabled={feedback.pending || !teamId} onClick={assign}>Assign team</button>
        </div>
      )}
      {request && !openRequest(request.status) && (
        <p className="text-sm text-slate-500">This request is {request.status}. A response team can only be assigned while the request is open.</p>
      )}
      {busyTeamIds.size > 0 && (
        <Field label="Teams already on a task">
          <p className="text-sm text-slate-700 dark:text-slate-200">
            {rowsOf(teams.data).filter((row) => busyTeamIds.has(row.id)).map((row) => `${row.teamName} (${row.teamType})`).join(", ") || "None"}
          </p>
        </Field>
      )}
    </Panel>
  );
}
