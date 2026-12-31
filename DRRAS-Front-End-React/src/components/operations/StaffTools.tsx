import { useEffect, useState, type FormEvent } from "react";
import { buttonClass, EnumSelect, Feedback, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList, TableActionButton, TableActions } from "../ui/FormBits";
import { api } from "../../lib/api";
import {
  label,
  membershipReason,
  membershipRole,
  nextRescueStatus,
  requestPersonRole,
  residencyClass,
  residencyContext,
  verificationStatus,
  when,
} from "../../lib/catalog";
import { useFeedback } from "../../lib/useFeedback";
import { useQuery } from "../../lib/useQuery";
import { urgentFirst } from "../../lib/urgency";

type Disaster = { id: string; disasterType: string; status?: string; description: string };
type Team = { id: string; teamName: string };
type Mission = { id: string; status: string; rescueTeamId: string; victimRequestId: string; notes?: string };
type Update = { id: string; message: string; createdAt?: string };
type Shelter = { id: string; name: string; status?: string };
type Resident = { id: string; name?: string; status?: string; peopleCount: number; shelterId: string };
type StayEvent = { id: string; eventType: string; message?: string; createdAt?: string };
type Person = { id: string; name?: string; phone?: string; identityStatus?: string };
type Member = { id: string; personId: string; role: string; reason?: string; leftAt?: string };
type Check = { id: string; previousStatus?: string; newStatus?: string; note?: string; createdAt?: string };
type Residency = { id: string; disasterEventId?: string; residency?: string; context?: string };
type Household = { id: string; type: string; compositionStatus?: string };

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
  const requests = useQuery<{ id: string; emergencyType: string; status: string; contactName?: string; contactNumber?: string; district?: string }[]>("/api/v1/victim-requests");
  const [requestId, setRequestId] = useState("");
  const [personId, setPersonId] = useState("");
  const [householdId, setHouseholdId] = useState("");
  const [people, setPeople] = useState<Person[] | null>(null);
  const [members, setMembers] = useState<Member[] | null>(null);
  const [member, setMember] = useState({ personId: "", role: "CHILD", reason: "JOINED" });
  const [closeReason, setCloseReason] = useState("SEPARATED");
  const [residencyForm, setResidencyForm] = useState({ residency: "RESIDENT", context: "PERMANENT" });
  const [checks, setChecks] = useState<Check[] | null>(null);
  const [residencies, setResidencies] = useState<Residency[] | null>(null);
  const [household, setHousehold] = useState<Household | null>(null);
  const [householdChecks, setHouseholdChecks] = useState<Check[] | null>(null);
  const [missionId, setMissionId] = useState("");
  const [missions, setMissions] = useState<Mission[] | null>(null);
  const [missionNotes, setMissionNotes] = useState<Update[] | null>(null);
  const [teams, setTeams] = useState<Team[] | null>(null);
  const [shelterId, setShelterId] = useState("");
  const [residentId, setResidentId] = useState("");
  const [residents, setResidents] = useState<Resident[] | null>(null);
  const [stayEvents, setStayEvents] = useState<StayEvent[] | null>(null);
  const [transferShelterId, setTransferShelterId] = useState("");

  useEffect(() => {
    if (!personId) {
      setChecks(null);
      setResidencies(null);
      return;
    }
    let active = true;
    Promise.all([
      api<Check[]>(`/api/v1/people/${personId}/verification`),
      api<Residency[]>(`/api/v1/people/${personId}/residencies`),
    ]).then(([identity, stays]) => {
      if (active) {
        setChecks(identity);
        setResidencies(stays);
      }
    }).catch(() => {
      if (active) {
        setChecks([]);
        setResidencies([]);
      }
    });
    return () => {
      active = false;
    };
  }, [personId]);

  useEffect(() => {
    if (!residentId) {
      setStayEvents(null);
      return;
    }
    let active = true;
    api<StayEvent[]>(`/api/v1/shelter-residents/${residentId}/events`)
      .then((rows) => {
        if (active) {
          setStayEvents(rows);
        }
      })
      .catch(() => {
        if (active) {
          setStayEvents([]);
        }
      });
    return () => {
      active = false;
    };
  }, [residentId]);

  useEffect(() => {
    if (!missionId) {
      setMissionNotes(null);
      return;
    }
    let active = true;
    api<Update[]>(`/api/v1/rescue-missions/${missionId}/updates`)
      .then((rows) => {
        if (active) {
          setMissionNotes(Array.isArray(rows) ? rows : []);
        }
      })
      .catch(() => {
        if (active) {
          setMissionNotes([]);
        }
      });
    return () => {
      active = false;
    };
  }, [missionId]);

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
      const identity = await api<Check[]>(`/api/v1/people/${personId}/verification`);
      setChecks(identity);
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
          residency: residencyForm.residency,
          context: residencyForm.context,
        }),
      });
      setResidencies(await api<Residency[]>(`/api/v1/people/${personId}/residencies`));
      return "Residency recorded.";
    });
  }

  async function openHousehold() {
    await feedback.run(async () => {
      const current = await api<Household>(`/api/v1/households/${householdId}`);
      setHousehold(current);
      setMembers(await api<Member[]>(`/api/v1/households/${householdId}/members`));
      setHouseholdChecks(await api<Check[]>(`/api/v1/households/${householdId}/verification`));
      return `${label(current.type)} household. Composition is ${label(current.compositionStatus)}.`;
    });
  }

  async function addMember(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await feedback.run(async () => {
      await api(`/api/v1/households/${householdId}/members`, { method: "POST", body: JSON.stringify(member) });
      setMembers(await api<Member[]>(`/api/v1/households/${householdId}/members`));
      return "Household member added.";
    });
  }

  async function closeMember(memberId: string) {
    await feedback.run(async () => {
      await api(`/api/v1/households/${householdId}/members/${memberId}/close`, {
        method: "POST",
        body: JSON.stringify({ reason: closeReason }),
      });
      setMembers(await api<Member[]>(`/api/v1/households/${householdId}/members`));
      return `Membership closed as ${label(closeReason)}.`;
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
      setHouseholdChecks(await api<Check[]>(`/api/v1/households/${householdId}/verification`));
      const current = await api<Household>(`/api/v1/households/${householdId}`);
      setHousehold(current);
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

  async function advanceMission(row: Mission, status: string) {
    await feedback.run(async () => {
      await api(`/api/v1/rescue-missions/${row.id}`, {
        method: "PUT",
        body: JSON.stringify({
          status,
          notes: row.notes,
          rescueTeamId: row.rescueTeamId,
          victimRequestId: row.victimRequestId,
        }),
      });
      onRefresh();
      setMissions(await api<Mission[]>("/api/v1/rescue-missions"));
      setMissionId(row.id);
      return `Mission is now ${label(status)}.`;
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

  async function checkOut(id = residentId) {
    if (!id) {
      return;
    }
    setResidentId(id);
    await feedback.run(async () => {
      await api(`/api/v1/shelter-residents/${id}/check-out`, { method: "POST" });
      setStayEvents(await api<StayEvent[]>(`/api/v1/shelter-residents/${id}/events`));
      return "Stay checked out. Occupancy is updated by the server.";
    });
  }

  async function transferStay() {
    await feedback.run(async () => {
      await api(`/api/v1/shelter-residents/${residentId}/transfer`, {
        method: "POST",
        body: JSON.stringify({ shelterId: transferShelterId }),
      });
      setStayEvents(await api<StayEvent[]>(`/api/v1/shelter-residents/${residentId}/events`));
      return "Stay transferred.";
    });
  }

  if (tab === "disasters") {
    return null;
  }

  return (
    <div className="space-y-4">
      <Feedback message={feedback.message} error={feedback.error} />
      {tab === "people" && (
        <Panel title="Identity, residency, and households">
          <IdSelect label="Victim request" required={false} value={requestId} onChange={setRequestId} options={(requests.data ?? []).map((row) => ({ id: row.id, label: `${row.contactName || label(row.emergencyType)} · ${label(row.status)}`, fields: [{ label: "Name", value: row.contactName ?? "" }, { label: "Phone", value: row.contactNumber ?? "" }, { label: "District", value: row.district ?? "" }] }))} />
          <div className="flex flex-wrap gap-2">
            <button type="button" className={quietButtonClass} disabled={!requestId} onClick={loadPeople}>People on this request</button>
          </div>
          <form onSubmit={linkPerson} className="grid gap-3 md:grid-cols-3">
            <Field label="Existing person">
              <select className={inputClass} name="personId" required defaultValue="">
                <option value="">Select</option>
                {(people ?? []).map((person) => <option key={person.id} value={person.id}>{person.name || person.id}</option>)}
              </select>
            </Field>
            <Field label="Role on the request">
              <select className={inputClass} name="role" defaultValue="MEMBER">
                {requestPersonRole.map((role) => <option key={role} value={role}>{label(role)}</option>)}
              </select>
            </Field>
            <button className={`${buttonClass} self-end`} type="submit" disabled={!requestId}>Link person</button>
          </form>
          <form onSubmit={findMatches} className="grid gap-3 md:grid-cols-4">
            <Field label="Disaster">
              <select className={inputClass} name="disasterEventId" required defaultValue="">
                <option value="">Select</option>
                {urgentFirst(disasters).map((row) => <option key={row.id} value={row.id}>{label(row.disasterType)} · {row.description}</option>)}
              </select>
            </Field>
            <Field label="Phone"><input className={inputClass} name="phone" /></Field>
            <Field label="Name"><input className={inputClass} name="name" /></Field>
            <button className={buttonClass} type="submit">Find possible matches</button>
          </form>
          {people && <RecordList selectedId={personId} onSelect={(id) => { setPersonId(id); setMember((current) => ({ ...current, personId: id })); }} rows={people.map((person) => ({ id: person.id, title: person.name || "Person", detail: person.phone ?? "", columns: [{ label: "Name", value: person.name || "-" }, { label: "Phone", value: person.phone ?? "-" }, { label: "Identity", value: label(person.identityStatus) }, { label: "Id", value: person.id }] }))} />}
          {people && people.length === 0 && <p className="text-sm text-slate-500">No people matched.</p>}
          <form onSubmit={verifyPerson} className="grid gap-3 md:grid-cols-3">
            <Field label="Identity status">
              <select className={inputClass} name="status" defaultValue="UNVERIFIED">
                {verificationStatus.map((status) => <option key={status} value={status}>{label(status)}</option>)}
              </select>
            </Field>
            <Field label="Note"><input className={inputClass} name="note" /></Field>
            <button className={`${buttonClass} self-end`} type="submit" disabled={!personId || feedback.pending}>Record verification</button>
          </form>
          {checks && <RecordList rows={checks.map((row) => ({ id: row.id, title: label(row.newStatus), detail: row.note || "", columns: [{ label: "From", value: label(row.previousStatus) }, { label: "To", value: label(row.newStatus) }, { label: "Note", value: row.note || "-" }, { label: "When", value: when(row.createdAt) }] }))} />}
          {checks && checks.length === 0 && <p className="text-sm text-slate-500">No identity checks are recorded for this person.</p>}
          <form onSubmit={recordResidency} className="grid gap-3 md:grid-cols-3">
            <Field label="Disaster">
              <select className={inputClass} name="disasterEventId" required defaultValue="">
                <option value="">Select</option>
                {urgentFirst(disasters).map((row) => <option key={row.id} value={row.id}>{label(row.disasterType)} · {row.description}</option>)}
              </select>
            </Field>
            <Field label="Residency"><EnumSelect value={residencyForm.residency} values={residencyClass} onChange={(residency) => setResidencyForm({ ...residencyForm, residency })} /></Field>
            <Field label="Context"><EnumSelect value={residencyForm.context} values={residencyContext} onChange={(context) => setResidencyForm({ ...residencyForm, context })} /></Field>
            <button className={buttonClass} type="submit" disabled={!personId || feedback.pending}>Record residency</button>
          </form>
          {residencies && <RecordList rows={residencies.map((row) => ({ id: row.id, title: label(row.residency), detail: label(row.context), columns: [{ label: "Residency", value: label(row.residency) }, { label: "Context", value: label(row.context) }, { label: "Disaster", value: disasters.find((item) => item.id === row.disasterEventId)?.disasterType ? label(disasters.find((item) => item.id === row.disasterEventId)?.disasterType) : "-" }] }))} />}
          <Field label="Household id"><input className={inputClass} value={householdId} onChange={(event) => setHouseholdId(event.target.value)} /></Field>
          <button type="button" className={quietButtonClass} disabled={!householdId} onClick={openHousehold}>Open household</button>
          {household && <p className="text-sm text-slate-600 dark:text-slate-300">{label(household.type)} · composition {label(household.compositionStatus)}</p>}
          <form onSubmit={addMember} className="grid gap-3 md:grid-cols-3">
            <IdSelect label="Person" value={member.personId} onChange={(id) => { setMember({ ...member, personId: id }); setPersonId(id); }} options={(people ?? []).map((person) => ({ id: person.id, label: person.name || person.id, fields: [{ label: "Name", value: person.name ?? "" }, { label: "Phone", value: person.phone ?? "" }] }))} />
            <Field label="Role"><EnumSelect value={member.role} values={membershipRole} onChange={(role) => setMember({ ...member, role })} /></Field>
            <Field label="Reason"><EnumSelect value={member.reason} values={membershipReason} onChange={(reason) => setMember({ ...member, reason })} /></Field>
            <button className={buttonClass} type="submit" disabled={!householdId || feedback.pending}>Add member</button>
          </form>
          <Field label="Reason for closing a membership">
            <EnumSelect value={closeReason} values={membershipReason} onChange={setCloseReason} />
          </Field>
          {members && (
            <RecordList
              rows={members.map((row) => ({
                id: row.id,
                title: label(row.role),
                detail: row.personId,
                columns: [
                  { label: "Role", value: label(row.role) },
                  { label: "Person", value: row.personId },
                  { label: "Status", value: row.leftAt ? "Closed" : "Active" },
                  { label: "Reason", value: label(row.reason) },
                  { label: "Left", value: when(row.leftAt) },
                ],
                actions: !row.leftAt ? (
                  <TableActions>
                    <TableActionButton action="Close membership" onClick={() => closeMember(row.id)} />
                  </TableActions>
                ) : undefined,
              }))}
            />
          )}
          <form onSubmit={verifyHousehold} className="grid gap-3 md:grid-cols-3">
            <Field label="Composition status">
              <select className={inputClass} name="status" defaultValue="UNVERIFIED">
                {verificationStatus.map((status) => <option key={status} value={status}>{label(status)}</option>)}
              </select>
            </Field>
            <Field label="Note"><input className={inputClass} name="note" /></Field>
            <button className={`${buttonClass} self-end`} type="submit" disabled={!householdId || feedback.pending}>Verify household</button>
          </form>
          {householdChecks && <RecordList rows={householdChecks.map((row) => ({ id: row.id, title: label(row.newStatus), detail: row.note || "", columns: [{ label: "From", value: label(row.previousStatus) }, { label: "To", value: label(row.newStatus) }, { label: "Note", value: row.note || "-" }, { label: "When", value: when(row.createdAt) }] }))} />}
        </Panel>
      )}

      {tab === "rescue" && (
        <Panel title="Mission progress">
          <form onSubmit={loadAvailable} className="grid gap-3 md:grid-cols-[1fr_auto] md:items-end">
            <Field label="Victim request">
              <select className={inputClass} name="victimRequestId" required defaultValue="">
                <option value="">Select</option>
                {urgentFirst(requests.data ?? []).map((row) => <option key={row.id} value={row.id}>{row.contactName || label(row.emergencyType)} · {label(row.status)}</option>)}
              </select>
            </Field>
            <button className={buttonClass} type="submit">Available teams</button>
          </form>
          {teams && <RecordList rows={teams.map((team) => ({ id: team.id, title: team.teamName, detail: team.id, columns: [{ label: "Team", value: team.teamName }, { label: "Id", value: team.id }] }))} />}
          {teams && teams.length === 0 && <p className="text-sm text-slate-500">No team is available for that request.</p>}
          <button type="button" className={quietButtonClass} onClick={loadMissions}>Load missions</button>
          {missions && (
            <RecordList
              selectedId={missionId}
              onSelect={setMissionId}
              rows={missions.map((row) => {
                const next = nextRescueStatus[row.status] ?? [];
                return {
                  id: row.id,
                  title: label(row.status),
                  detail: row.id,
                  columns: [
                    { label: "Status", value: label(row.status) },
                    { label: "Team", value: row.rescueTeamId },
                    { label: "Request", value: row.victimRequestId },
                    { label: "Notes", value: row.notes || "-" },
                    { label: "Id", value: row.id },
                  ],
                  actions: (
                    <TableActions>
                      {next.map((status) => (
                        <TableActionButton key={status} action={status} onClick={() => advanceMission(row, status)} />
                      ))}
                      {next.length === 0 && <span className="text-xs text-slate-400">-</span>}
                    </TableActions>
                  ),
                };
              })}
            />
          )}
          {missionNotes && <RecordList rows={missionNotes.map((row) => ({ id: row.id, title: row.message, detail: when(row.createdAt), columns: [{ label: "Update", value: row.message }, { label: "When", value: when(row.createdAt) }] }))} />}
          {missionNotes && missionNotes.length === 0 && <p className="text-sm text-slate-500">This mission has no field updates yet.</p>}
        </Panel>
      )}

      {tab === "shelters" && (
        <Panel title="Occupancy">
          <IdSelect label="Shelter" value={shelterId} onChange={setShelterId} required={false} options={shelters.map((shelter) => ({ id: shelter.id, label: `${shelter.name} · ${label(shelter.status)}` }))} />
          {shelterId && (
            <button type="button" className={quietButtonClass} onClick={loadResidents}>Active stays</button>
          )}
          {residents && (
            <RecordList
              selectedId={residentId}
              onSelect={setResidentId}
              rows={residents.map((stay) => ({
                id: stay.id,
                title: stay.name || "Stay",
                detail: `${stay.peopleCount} people`,
                columns: [
                  { label: "Name", value: stay.name || "-" },
                  { label: "People", value: String(stay.peopleCount) },
                  { label: "Status", value: label(stay.status || "CHECKED_IN") },
                  { label: "Shelter", value: stay.shelterId },
                  { label: "Id", value: stay.id },
                ],
                actions: (
                  <TableActions>
                    <TableActionButton action="Check out" onClick={() => checkOut(stay.id)} />
                  </TableActions>
                ),
              }))}
            />
          )}
          {residents && residents.length === 0 && <p className="text-sm text-slate-500">No active stays match this shelter.</p>}
          <div className="grid gap-3 md:grid-cols-[1fr_auto] md:items-end">
            <IdSelect label="Transfer to" value={transferShelterId} onChange={setTransferShelterId} required={false} options={shelters.map((shelter) => ({ id: shelter.id, label: shelter.name }))} />
            <button type="button" className={buttonClass} disabled={!residentId || !transferShelterId} onClick={transferStay}>Transfer</button>
          </div>
          {stayEvents && <RecordList rows={stayEvents.map((row) => ({ id: row.id, title: label(row.eventType), detail: row.message || "", columns: [{ label: "Event", value: label(row.eventType) }, { label: "Detail", value: row.message || "-" }, { label: "When", value: when(row.createdAt) }] }))} />}
          {stayEvents && stayEvents.length === 0 && <p className="text-sm text-slate-500">This stay has no history yet.</p>}
        </Panel>
      )}
    </div>
  );
}
