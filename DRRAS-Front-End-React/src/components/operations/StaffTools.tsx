import { useState, type FormEvent } from "react";
import { buttonClass, Feedback, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList } from "../ui/FormBits";
import { api } from "../../lib/api";
import { useFeedback } from "../../lib/useFeedback";

type Disaster = { id: string; disasterType: string; status?: string; description: string };
type Zone = { id: string; zoneName: string; riskLevel?: string; riskScore?: number; disasterEventId?: string };
type Team = { id: string; teamName: string };
type Mission = { id: string; status: string; rescueTeamId: string; victimRequestId: string; notes?: string };
type Shelter = { id: string; name: string; status?: string };
type Resident = { id: string; name?: string; status?: string; peopleCount: number; shelterId: string };
type Person = { id: string; name?: string; phone?: string; identityStatus?: string };
type Member = { id: string; personId: string; role: string; leftAt?: string };
type History = { id: string; eventType?: string; message?: string; newStatus?: string; createdAt?: string };

const nextDisaster: Record<string, string[]> = {
  UNVERIFIED: ["ACTIVE", "DISMISSED"],
  ACTIVE: ["CONTAINED", "RESOLVED"],
  CONTAINED: ["ACTIVE", "RESOLVED"],
  RESOLVED: ["ACTIVE"],
  DISMISSED: [],
};
const nextMission: Record<string, string[]> = {
  PENDING: ["IN_PROGRESS", "FAILED"],
  IN_PROGRESS: ["COMPLETED", "FAILED"],
  COMPLETED: [],
  FAILED: [],
};
const nextShelter: Record<string, string[]> = {
  OPEN: ["SUSPENDED", "CLOSED"],
  SUSPENDED: ["OPEN", "CLOSED"],
  CLOSED: ["OPEN"],
};
const roles = ["HEAD", "SPOUSE", "CHILD", "PARENT", "DEPENDENT", "GUARDIAN", "UNACCOMPANIED"];
const reasons = ["JOINED", "SEPARATED", "TEMPORARY_CARE", "REUNIFIED", "MOVED", "CORRECTION"];
const verification = ["UNVERIFIED", "DETAILS_PENDING", "UNDER_VERIFICATION", "VERIFIED", "NEEDS_CORRECTION"];
const residency = ["RESIDENT", "NON_RESIDENT", "UNKNOWN"];
const contexts = ["PERMANENT", "DISPLACED", "TOURIST", "TEMPORARY_WORKER", "STUDENT", "VISITING"];
const riskLevels = ["LOW", "MEDIUM", "HIGH", "CRITICAL"];

export default function StaffTools({
  tab,
  disasters,
  shelters,
  onRefresh,
}: {
  tab: "disasters" | "people" | "rescue" | "shelters";
  disasters: Disaster[];
  shelters: Shelter[];
  onRefresh: () => void;
}) {
  const feedback = useFeedback();
  const [disasterId, setDisasterId] = useState("");
  const [zoneId, setZoneId] = useState("");
  const [zones, setZones] = useState<Zone[] | null>(null);
  const [history, setHistory] = useState<History[] | null>(null);
  const [requestId, setRequestId] = useState("");
  const [personId, setPersonId] = useState("");
  const [householdId, setHouseholdId] = useState("");
  const [people, setPeople] = useState<Person[] | null>(null);
  const [members, setMembers] = useState<Member[] | null>(null);
  const [member, setMember] = useState({ personId: "", role: "CHILD", reason: "JOINED" });
  const [missionId, setMissionId] = useState("");
  const [missions, setMissions] = useState<Mission[] | null>(null);
  const [teams, setTeams] = useState<Team[] | null>(null);
  const [shelterId, setShelterId] = useState("");
  const [residentId, setResidentId] = useState("");
  const [residents, setResidents] = useState<Resident[] | null>(null);
  const [transferShelterId, setTransferShelterId] = useState("");

  async function loadZones() {
    await feedback.run(async () => {
      setZones(await api<Zone[]>("/api/v1/disaster-zones/high-risk"));
      return "High-risk zones loaded.";
    });
  }

  async function loadDisasterHistory() {
    await feedback.run(async () => {
      setHistory(await api<History[]>(`/api/v1/disaster-events/${disasterId}/events`));
      return "Disaster history loaded.";
    });
  }

  async function advanceDisaster(status: string) {
    await feedback.run(async () => {
      const current = await api<Disaster & { startTime: string; locationId: string; severity?: string }>(`/api/v1/disaster-events/${disasterId}`);
      await api(`/api/v1/disaster-events/${disasterId}`, {
        method: "PUT",
        body: JSON.stringify({
          disasterType: current.disasterType,
          description: current.description,
          startTime: current.startTime,
          severity: current.severity,
          locationId: current.locationId,
          status,
        }),
      });
      onRefresh();
      return `Disaster is now ${status}.`;
    });
  }

  async function overrideRisk(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await feedback.run(async () => {
      await api(`/api/v1/disaster-zones/${zoneId}/risk-overrides`, {
        method: "POST",
        body: JSON.stringify({ riskLevel: form.get("riskLevel"), reason: form.get("reason") }),
      });
      return "Manual risk override recorded. Recalculation stays a separate action.";
    });
  }

  async function recalculate() {
    await feedback.run(async () => {
      await api(`/api/v1/disaster-zones/${zoneId}/risk-recalculations`, { method: "POST" });
      return "Risk recalculated from recorded inputs.";
    });
  }

  async function loadRiskHistory() {
    await feedback.run(async () => {
      setHistory(await api<History[]>(`/api/v1/disaster-zones/${zoneId}/risk-history`));
      return "Risk history loaded.";
    });
  }

  async function loadPeople() {
    await feedback.run(async () => {
      setPeople(await api<Person[]>(`/api/v1/victim-requests/${requestId}/people`));
      return "People linked to the request loaded.";
    });
  }

  async function linkPerson(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await feedback.run(async () => {
      await api(`/api/v1/victim-requests/${requestId}/link-person`, {
        method: "POST",
        body: JSON.stringify({ personId: form.get("personId"), role: form.get("role") }),
      });
      return "Existing person linked. A new person was not created.";
    });
  }

  async function findMatches(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const params = new URLSearchParams({ disasterEventId: String(form.get("disasterEventId")) });
    const phone = String(form.get("phone") ?? "");
    const name = String(form.get("name") ?? "");
    if (phone) params.set("phone", phone);
    if (name) params.set("name", name);
    await feedback.run(async () => {
      const matches = await api<{ personId: string; name?: string; phone?: string; identityStatus?: string }[]>(
        `/api/v1/people/possible-matches?${params.toString()}`,
      );
      setPeople(matches.map((match) => ({
        id: match.personId,
        name: match.name,
        phone: match.phone,
        identityStatus: match.identityStatus,
      })));
      return "Possible matches loaded. Linking still requires a separate action.";
    });
  }

  async function verifyPerson(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await feedback.run(async () => {
      await api(`/api/v1/people/${personId}/verification`, {
        method: "POST",
        body: JSON.stringify({ status: form.get("status"), note: form.get("note") }),
      });
      return "Identity verification recorded.";
    });
  }

  async function recordResidency(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await feedback.run(async () => {
      await api(`/api/v1/people/${personId}/residencies`, {
        method: "POST",
        body: JSON.stringify({
          disasterEventId: form.get("disasterEventId"),
          residency: form.get("residency"),
          context: form.get("context"),
        }),
      });
      return "Residency recorded.";
    });
  }

  async function loadMembers() {
    await feedback.run(async () => {
      setMembers(await api<Member[]>(`/api/v1/households/${householdId}/members`));
      return "Household members loaded.";
    });
  }

  async function addMember(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await feedback.run(async () => {
      await api(`/api/v1/households/${householdId}/members`, { method: "POST", body: JSON.stringify(member) });
      return "Household member added.";
    });
  }

  async function closeMember(memberId: string) {
    await feedback.run(async () => {
      await api(`/api/v1/households/${householdId}/members/${memberId}/close`, {
        method: "POST",
        body: JSON.stringify({ reason: "SEPARATED" }),
      });
      return "Membership closed.";
    });
  }

  async function verifyHousehold(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await feedback.run(async () => {
      await api(`/api/v1/households/${householdId}/verification`, {
        method: "POST",
        body: JSON.stringify({ status: form.get("status"), note: form.get("note") }),
      });
      return "Household composition verification recorded.";
    });
  }

  async function loadMissions() {
    await feedback.run(async () => {
      setMissions(await api<Mission[]>("/api/v1/rescue-missions"));
      return "Missions loaded.";
    });
  }

  async function loadAvailable(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await feedback.run(async () => {
      setTeams(await api<Team[]>(`/api/v1/rescue-teams/available?victimRequestId=${form.get("victimRequestId")}`));
      return "Available teams loaded for that request.";
    });
  }

  async function advanceMission(status: string) {
    await feedback.run(async () => {
      const current = await api<Mission>(`/api/v1/rescue-missions/${missionId}`);
      await api(`/api/v1/rescue-missions/${missionId}`, {
        method: "PUT",
        body: JSON.stringify({
          status,
          notes: current.notes,
          rescueTeamId: current.rescueTeamId,
          victimRequestId: current.victimRequestId,
        }),
      });
      onRefresh();
      return `Mission is now ${status}.`;
    });
  }

  async function loadResidents() {
    await feedback.run(async () => {
      const params = new URLSearchParams({ activeOnly: "true" });
      if (shelterId) params.set("shelterId", shelterId);
      setResidents(await api<Resident[]>(`/api/v1/shelter-residents?${params.toString()}`));
      return "Active stays loaded.";
    });
  }

  async function changeShelter(status: string) {
    await feedback.run(async () => {
      await api(`/api/v1/shelters/${shelterId}/status`, { method: "POST", body: JSON.stringify({ status }) });
      onRefresh();
      return `Shelter is now ${status}.`;
    });
  }

  async function checkOut() {
    await feedback.run(async () => {
      await api(`/api/v1/shelter-residents/${residentId}/check-out`, { method: "POST" });
      return "Stay checked out. Occupancy is updated by the server.";
    });
  }

  async function transferStay() {
    await feedback.run(async () => {
      await api(`/api/v1/shelter-residents/${residentId}/transfer`, {
        method: "POST",
        body: JSON.stringify({ shelterId: transferShelterId }),
      });
      return "Stay transferred.";
    });
  }

  return (
    <div className="space-y-6">
      <Feedback message={feedback.message} error={feedback.error} />
      {tab === "disasters" && (
        <Panel title="Status, zones, and risk">
          <div className="flex flex-wrap gap-2">
            <button type="button" className={quietButtonClass} onClick={loadZones}>Load high-risk zones</button>
          </div>
          {zones && <RecordList rows={zones.map((zone) => ({ id: zone.id, title: zone.zoneName, detail: `${zone.riskLevel ?? "UNASSESSED"} · score ${zone.riskScore ?? "none"}` }))} />}
          {zones && zones.length === 0 && <p className="text-sm text-slate-500">No high-risk zones are recorded.</p>}
          <IdSelect label="Disaster" value={disasterId} onChange={setDisasterId} required={false} options={disasters.map((row) => ({ id: row.id, label: `${row.disasterType} · ${row.status ?? "status not set"}` }))} />
          {disasterId && (
            <div className="flex flex-wrap gap-2">
              {(nextDisaster[disasters.find((row) => row.id === disasterId)?.status ?? ""] ?? []).map((status) => (
                <button key={status} type="button" className={buttonClass} onClick={() => advanceDisaster(status)}>{status}</button>
              ))}
              <button type="button" className={quietButtonClass} onClick={loadDisasterHistory}>History</button>
            </div>
          )}
          <Field label="Zone id"><input className={inputClass} value={zoneId} onChange={(event) => setZoneId(event.target.value)} /></Field>
          <form onSubmit={overrideRisk} className="grid gap-3 md:grid-cols-3">
            <Field label="Override level">
              <select className={inputClass} name="riskLevel" defaultValue="HIGH">{riskLevels.map((level) => <option key={level}>{level}</option>)}</select>
            </Field>
            <Field label="Reason"><input className={inputClass} name="reason" required /></Field>
            <button className={`${buttonClass} self-end`} type="submit" disabled={!zoneId}>Record override</button>
          </form>
          <div className="flex flex-wrap gap-2">
            <button type="button" className={quietButtonClass} disabled={!zoneId} onClick={recalculate}>Recalculate risk</button>
            <button type="button" className={quietButtonClass} disabled={!zoneId} onClick={loadRiskHistory}>Risk history</button>
          </div>
          {history && <RecordList rows={history.map((row) => ({ id: row.id, title: row.eventType || row.newStatus || "Event", detail: row.message || row.createdAt || row.id }))} />}
        </Panel>
      )}

      {tab === "people" && (
        <Panel title="Households, identity, and residency">
          <Field label="Victim request id"><input className={inputClass} value={requestId} onChange={(event) => setRequestId(event.target.value)} /></Field>
          <div className="flex flex-wrap gap-2">
            <button type="button" className={quietButtonClass} disabled={!requestId} onClick={loadPeople}>People on this request</button>
          </div>
          <form onSubmit={linkPerson} className="grid gap-3 md:grid-cols-3">
            <Field label="Existing person id"><input className={inputClass} name="personId" required /></Field>
            <Field label="Role">
              <select className={inputClass} name="role" defaultValue="MEMBER"><option>PRIMARY_CONTACT</option><option>MEMBER</option></select>
            </Field>
            <button className={`${buttonClass} self-end`} type="submit" disabled={!requestId}>Link person</button>
          </form>
          <form onSubmit={findMatches} className="grid gap-3 md:grid-cols-4">
            <Field label="Disaster id"><input className={inputClass} name="disasterEventId" required /></Field>
            <Field label="Phone"><input className={inputClass} name="phone" /></Field>
            <Field label="Name"><input className={inputClass} name="name" /></Field>
            <button className={buttonClass} type="submit">Find possible matches</button>
          </form>
          {people && <RecordList rows={people.map((person) => ({ id: person.id, title: person.name || person.id, detail: `${person.phone ?? ""} ${person.identityStatus ?? ""}`.trim() }))} />}
          {people && people.length === 0 && <p className="text-sm text-slate-500">No people matched.</p>}
          <Field label="Person id"><input className={inputClass} value={personId} onChange={(event) => setPersonId(event.target.value)} /></Field>
          <form onSubmit={verifyPerson} className="grid gap-3 md:grid-cols-3">
            <Field label="Identity status">
              <select className={inputClass} name="status">{verification.map((status) => <option key={status}>{status}</option>)}</select>
            </Field>
            <Field label="Note"><input className={inputClass} name="note" /></Field>
            <button className={`${buttonClass} self-end`} type="submit" disabled={!personId}>Record verification</button>
          </form>
          <form onSubmit={recordResidency} className="grid gap-3 md:grid-cols-3">
            <Field label="Disaster id"><input className={inputClass} name="disasterEventId" required /></Field>
            <Field label="Residency"><select className={inputClass} name="residency">{residency.map((value) => <option key={value}>{value}</option>)}</select></Field>
            <Field label="Context"><select className={inputClass} name="context">{contexts.map((value) => <option key={value}>{value}</option>)}</select></Field>
            <button className={buttonClass} type="submit" disabled={!personId}>Record residency</button>
          </form>
          <Field label="Household id"><input className={inputClass} value={householdId} onChange={(event) => setHouseholdId(event.target.value)} /></Field>
          <button type="button" className={quietButtonClass} disabled={!householdId} onClick={loadMembers}>Load members</button>
          <form onSubmit={addMember} className="grid gap-3 md:grid-cols-3">
            <Field label="Person id"><input className={inputClass} value={member.personId} required onChange={(event) => setMember({ ...member, personId: event.target.value })} /></Field>
            <Field label="Role"><select className={inputClass} value={member.role} onChange={(event) => setMember({ ...member, role: event.target.value })}>{roles.map((role) => <option key={role}>{role}</option>)}</select></Field>
            <Field label="Reason"><select className={inputClass} value={member.reason} onChange={(event) => setMember({ ...member, reason: event.target.value })}>{reasons.map((reason) => <option key={reason}>{reason}</option>)}</select></Field>
            <button className={buttonClass} type="submit" disabled={!householdId}>Add member</button>
          </form>
          {members && members.map((row) => (
            <div key={row.id} className="flex flex-wrap items-center gap-2 text-sm">
              <span>{row.role} · {row.personId} {row.leftAt ? "· closed" : ""}</span>
              {!row.leftAt && <button type="button" className={quietButtonClass} onClick={() => closeMember(row.id)}>Close membership</button>}
            </div>
          ))}
          <form onSubmit={verifyHousehold} className="grid gap-3 md:grid-cols-3">
            <Field label="Composition status"><select className={inputClass} name="status">{verification.map((status) => <option key={status}>{status}</option>)}</select></Field>
            <Field label="Note"><input className={inputClass} name="note" /></Field>
            <button className={`${buttonClass} self-end`} type="submit" disabled={!householdId}>Verify household</button>
          </form>
        </Panel>
      )}

      {tab === "rescue" && (
        <Panel title="Mission progress">
          <form onSubmit={loadAvailable} className="grid gap-3 md:grid-cols-[1fr_auto] md:items-end">
            <Field label="Victim request id"><input className={inputClass} name="victimRequestId" required /></Field>
            <button className={buttonClass} type="submit">Available teams</button>
          </form>
          {teams && <RecordList rows={teams.map((team) => ({ id: team.id, title: team.teamName, detail: team.id }))} />}
          {teams && teams.length === 0 && <p className="text-sm text-slate-500">No team is available for that request.</p>}
          <button type="button" className={quietButtonClass} onClick={loadMissions}>Load missions</button>
          {missions && (
            <Field label="Mission">
              <select className={inputClass} value={missionId} onChange={(event) => setMissionId(event.target.value)}>
                <option value="">Select</option>
                {missions.map((mission) => <option key={mission.id} value={mission.id}>{mission.status} · {mission.id}</option>)}
              </select>
            </Field>
          )}
          {missionId && (
            <div className="flex flex-wrap gap-2">
              {(nextMission[missions?.find((mission) => mission.id === missionId)?.status ?? ""] ?? []).map((status) => (
                <button key={status} type="button" className={buttonClass} onClick={() => advanceMission(status)}>{status}</button>
              ))}
            </div>
          )}
        </Panel>
      )}

      {tab === "shelters" && (
        <Panel title="Occupancy">
          <IdSelect label="Shelter" value={shelterId} onChange={setShelterId} required={false} options={shelters.map((shelter) => ({ id: shelter.id, label: `${shelter.name} · ${shelter.status ?? "status not set"}` }))} />
          {shelterId && (
            <div className="flex flex-wrap gap-2">
              {(nextShelter[shelters.find((shelter) => shelter.id === shelterId)?.status ?? ""] ?? []).map((status) => (
                <button key={status} type="button" className={buttonClass} onClick={() => changeShelter(status)}>{status}</button>
              ))}
              <button type="button" className={quietButtonClass} onClick={loadResidents}>Active stays</button>
            </div>
          )}
          {residents && <RecordList rows={residents.map((stay) => ({ id: stay.id, title: stay.name || stay.id, detail: `${stay.peopleCount} people · ${stay.status ?? "checked in"}` }))} />}
          {residents && residents.length === 0 && <p className="text-sm text-slate-500">No active stays match this shelter.</p>}
          <Field label="Stay id"><input className={inputClass} value={residentId} onChange={(event) => setResidentId(event.target.value)} /></Field>
          <button type="button" className={quietButtonClass} disabled={!residentId} onClick={checkOut}>Check out</button>
          <div className="grid gap-3 md:grid-cols-[1fr_auto] md:items-end">
            <IdSelect label="Transfer to" value={transferShelterId} onChange={setTransferShelterId} required={false} options={shelters.map((shelter) => ({ id: shelter.id, label: shelter.name }))} />
            <button type="button" className={buttonClass} disabled={!residentId || !transferShelterId} onClick={transferStay}>Transfer</button>
          </div>
        </Panel>
      )}
    </div>
  );
}
