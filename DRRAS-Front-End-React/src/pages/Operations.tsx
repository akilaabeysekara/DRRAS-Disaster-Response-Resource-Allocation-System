import { useEffect, useState, type FormEvent } from "react";
import { useSearchParams } from "react-router-dom";
import StaffTools from "../components/operations/StaffTools";
import ZoneBoard from "../components/operations/ZoneBoard";
import { AsyncNotice, buttonClass, EnumSelect, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList, SectionTabs, successTextClass, TableActionButton, TableActions } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { useAuth } from "../context/AuthContext";
import { useAnnounce } from "../lib/alerts";
import { api } from "../lib/api";
import { disasterSeverity, householdType, label, nextDisasterStatus, nextRescueStatus, nextShelterStatus, teamType, vulnerabilityLevel, when } from "../lib/catalog";
import { isStaff } from "../lib/roles";
import { districts, provinces } from "../lib/districts";
import { useQuery } from "../lib/useQuery";

type Disaster = { id: string; disasterType: string; description: string; status?: string; severity?: string; startTime?: string; locationId?: string };
type Shelter = { id: string; name: string; status?: string; capacity: number; availableCapacity?: number; contactNumber?: string; facilities?: string; locationId?: string };
type Team = { id: string; teamName: string; teamType: string; available?: boolean; organization?: string; phone?: string; capacity?: number };
type Mission = { id: string; status: string; rescueTeamId: string; victimRequestId: string; notes?: string };
type Person = { id: string; name?: string; phone?: string };
type Household = { id: string; type: string };
type RequestChoice = { id: string; emergencyType: string; status: string; contactName?: string; contactNumber?: string; numberOfPeople?: number; district?: string; condition?: string };
type PlaceChoice = { id: string; address?: string; district?: string; province?: string; latitude?: number; longitude?: number };

const emergencyTypes = ["FLOOD", "LANDSLIDE", "EARTHQUAKE", "FIRE", "STORM", "TSUNAMI", "OTHER"];

function localDateTime(value: string): string {
  return value.length === 16 ? `${value}:00` : value;
}

export default function Operations() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const [params, setParams] = useSearchParams();
  const requestedTab = params.get("tab");
  const tab = requestedTab === "people" || requestedTab === "rescue" || requestedTab === "shelters" ? requestedTab : "disasters";
  const visibleTab = !staff && (tab === "people" || tab === "rescue") ? "disasters" : tab;
  const tabs = (staff ? ["disasters", "people", "rescue", "shelters"] : ["disasters", "shelters"]) as Array<typeof tab>;
  const disasters = useQuery<Disaster[]>("/api/v1/disaster-events");
  const shelters = useQuery<Shelter[]>("/api/v1/shelters");
  const teams = useQuery<Team[]>(staff ? "/api/v1/rescue-teams" : null);
  const missions = useQuery<Mission[]>(staff ? "/api/v1/rescue-missions" : null);
  const requests = useQuery<RequestChoice[]>(staff ? "/api/v1/victim-requests" : null);
  const places = useQuery<PlaceChoice[]>(staff ? "/api/v1/geo-locations" : null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  useAnnounce(error, message);
  const [place, setPlace] = useState({ latitude: "", longitude: "", address: "", district: "", province: "" });
  const [disaster, setDisaster] = useState({ disasterType: "FLOOD", description: "", startTime: "", severity: "HIGH", status: "ACTIVE", locationId: "" });
  const [editingDisasterId, setEditingDisasterId] = useState("");
  const [zone, setZone] = useState({ zoneName: "", disasterEventId: "", locationId: "", affectedPopulation: "", vulnerabilityLevel: "HIGH" });
  const [personForm, setPersonForm] = useState({ requestId: "", name: "", phone: "" });
  const [household, setHousehold] = useState({ type: "FAMILY", personId: "" });
  const [team, setTeam] = useState({ teamName: "", organization: "", phone: "", teamType: "MEDICAL", capacity: "4" });
  const [editingTeamId, setEditingTeamId] = useState("");
  const [mission, setMission] = useState({ rescueTeamId: "", victimRequestId: "", notes: "" });
  const [update, setUpdate] = useState({ rescueMissionId: "", message: "" });
  const [shelter, setShelter] = useState({ name: "", capacity: "50", contactNumber: "", facilities: "", locationId: "", status: "OPEN" });
  const [editingShelterId, setEditingShelterId] = useState("");
  const [linkedPeople, setLinkedPeople] = useState<Person[]>([]);
  const [stay, setStay] = useState({ shelterId: "", victimRequestId: "", name: "", peopleCount: "1" });
  const [shelterHistoryId, setShelterHistoryId] = useState("");
  const focusedId = params.get("id") ?? "";
  const focusedZoneId = params.get("zone") ?? "";
  const selectedDisasterId = editingDisasterId || (visibleTab === "disasters" ? focusedId : "");
  const selectedShelterId = editingShelterId || (visibleTab === "shelters" ? focusedId : "");
  const visibleShelterHistoryId = shelterHistoryId || (visibleTab === "shelters" ? focusedId : "");
  const shelterHistory = useQuery<{ id: string; eventType: string; message?: string; createdAt?: string }[]>(
    visibleShelterHistoryId ? `/api/v1/shelters/${visibleShelterHistoryId}/events` : null,
  );

  useEffect(() => {
    if (!personForm.requestId) {
      setLinkedPeople([]);
      return;
    }
    let active = true;
    api<Person[]>(`/api/v1/victim-requests/${personForm.requestId}/people`)
      .then((rows) => {
        if (active) {
          setLinkedPeople(rows);
        }
      })
      .catch(() => {
        if (active) {
          setLinkedPeople([]);
        }
      });
    return () => {
      active = false;
    };
  }, [personForm.requestId]);

  function chooseRequest(id: string, into: "person" | "mission" | "stay") {
    const request = (requests.data ?? []).find((row) => row.id === id);
    if (into === "person") {
      setPersonForm({ requestId: id, name: request?.contactName ?? "", phone: request?.contactNumber ?? "" });
    }
    if (into === "mission") {
      setMission((current) => ({ ...current, victimRequestId: id }));
    }
    if (into === "stay") {
      setStay((current) => ({ ...current, victimRequestId: id, name: request?.contactName ?? current.name, peopleCount: String(request?.numberOfPeople ?? current.peopleCount) }));
    }
  }

  function choosePerson(id: string) {
    const person = linkedPeople.find((row) => row.id === id);
    setHousehold((current) => ({ ...current, personId: id }));
    if (person) {
      setPersonForm((current) => ({ ...current, name: person.name ?? current.name, phone: person.phone ?? current.phone }));
    }
  }

  function chooseDisaster(row: Disaster) {
    setEditingDisasterId(row.id);
    setDisaster({
      disasterType: row.disasterType,
      description: row.description,
      startTime: (row.startTime ?? "").slice(0, 16),
      severity: row.severity ?? "HIGH",
      status: row.status ?? "ACTIVE",
      locationId: row.locationId ?? "",
    });
    setZone((current) => ({ ...current, disasterEventId: row.id }));
  }

  function chooseShelter(row: Shelter) {
    setEditingShelterId(row.id);
    setShelterHistoryId(row.id);
    setShelter({
      name: row.name,
      capacity: String(row.capacity ?? ""),
      contactNumber: row.contactNumber ?? "",
      facilities: row.facilities ?? "",
      locationId: row.locationId ?? "",
      status: row.status ?? "OPEN",
    });
    setStay((current) => ({ ...current, shelterId: row.id }));
  }

  function chooseTeam(row: Team) {
    setEditingTeamId(row.id);
    setTeam({
      teamName: row.teamName,
      organization: row.organization ?? "",
      phone: row.phone ?? "",
      teamType: row.teamType,
      capacity: String(row.capacity ?? ""),
    });
    setMission((current) => ({ ...current, rescueTeamId: row.id }));
  }

  async function run(action: () => Promise<void>) {
    setError("");
    setMessage("");
    try {
      await action();
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Request failed");
    }
  }

  async function createLocation() {
    return api<{ id: string }>("/api/v1/geo-locations", {
      method: "POST",
      body: JSON.stringify({
        latitude: Number(place.latitude),
        longitude: Number(place.longitude),
        address: place.address,
        district: place.district,
        province: place.province,
      }),
    });
  }

  async function createDisaster(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      if (editingDisasterId) {
        const updated = await api<Disaster>(`/api/v1/disaster-events/${editingDisasterId}`, {
          method: "PUT",
          body: JSON.stringify({
            disasterType: disaster.disasterType,
            description: disaster.description,
            startTime: localDateTime(disaster.startTime),
            severity: disaster.severity,
            status: disaster.status,
            locationId: disaster.locationId,
          }),
        });
        setMessage(`Disaster ${updated.id} updated.`);
        disasters.reload();
        return;
      }
      const location = await createLocation();
      const created = await api<Disaster>("/api/v1/disaster-events", {
        method: "POST",
        body: JSON.stringify({
          ...disaster,
          startTime: localDateTime(disaster.startTime),
          locationId: location.id,
          latitude: Number(place.latitude),
          longitude: Number(place.longitude),
          address: place.address,
          district: place.district,
          province: place.province,
        }),
      });
      setMessage(`Disaster ${created.id} recorded at the selected point.`);
      disasters.reload();
    });
  }

  async function createZone(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const created = await api<{ id: string }>("/api/v1/disaster-zones", {
        method: "POST",
        body: JSON.stringify({
          zoneName: zone.zoneName,
          disasterEventId: zone.disasterEventId,
          locationId: zone.locationId,
          affectedPopulation: zone.affectedPopulation ? Number(zone.affectedPopulation) : undefined,
          vulnerabilityLevel: zone.vulnerabilityLevel,
        }),
      });
      setMessage(`Risk zone ${created.id} recorded. The calculated risk stays separate from any manual override.`);
    });
  }

  async function addPerson(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const created = await api<Person>(`/api/v1/victim-requests/${personForm.requestId}/people`, {
        method: "POST",
        body: JSON.stringify({ name: personForm.name, phone: personForm.phone }),
      });
      setHousehold((current) => ({ ...current, personId: created.id }));
      setMessage(`Person ${created.id} linked to the request. Create the household next.`);
    });
  }

  async function addHousehold(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const created = await api<Household>("/api/v1/households", {
        method: "POST",
        body: JSON.stringify(household),
      });
      setMessage(`Household ${created.id} is ${created.type}.`);
    });
  }

  async function addTeam(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      if (editingTeamId) {
        await api(`/api/v1/rescue-teams/${editingTeamId}`, {
          method: "PUT",
          body: JSON.stringify({ ...team, capacity: Number(team.capacity), available: true }),
        });
        setMessage("Rescue team updated.");
      } else {
        await api("/api/v1/rescue-teams", {
          method: "POST",
          body: JSON.stringify({ ...team, capacity: Number(team.capacity), available: true }),
        });
        setMessage("Rescue team recorded.");
      }
      teams.reload();
    });
  }

  async function addMission(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      await api("/api/v1/rescue-missions", {
        method: "POST",
        body: JSON.stringify({ ...mission, status: "PENDING" }),
      });
      setMessage("Rescue mission recorded. It stays pending until a person advances it.");
      missions.reload();
    });
  }

  async function addUpdate(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      await api("/api/v1/rescue-updates", { method: "POST", body: JSON.stringify(update) });
      setMessage("Rescue update recorded.");
    });
  }

  async function advanceDisaster(row: Disaster, status: string) {
    await run(async () => {
      const current = await api<Disaster & { startTime: string; locationId: string; severity?: string }>(`/api/v1/disaster-events/${row.id}`);
      await api(`/api/v1/disaster-events/${row.id}`, {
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
      setMessage(`${label(row.disasterType)} is now ${label(status)}.`);
      disasters.reload();
    });
  }

  async function advanceMission(row: Mission, status: string) {
    await run(async () => {
      await api(`/api/v1/rescue-missions/${row.id}`, {
        method: "PUT",
        body: JSON.stringify({
          status,
          notes: row.notes ?? "",
          rescueTeamId: row.rescueTeamId,
          victimRequestId: row.victimRequestId,
        }),
      });
      setMessage(`Mission is now ${label(status)}.`);
      missions.reload();
      teams.reload();
    });
  }

  async function changeShelter(row: Shelter, status: string) {
    await run(async () => {
      await api(`/api/v1/shelters/${row.id}/status`, { method: "POST", body: JSON.stringify({ status }) });
      setMessage(`Shelter is now ${label(status)}.`);
      shelters.reload();
    });
  }

  async function addShelter(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      if (editingShelterId) {
        const updated = await api<Shelter>(`/api/v1/shelters/${editingShelterId}`, {
          method: "PUT",
          body: JSON.stringify({
            name: shelter.name,
            capacity: Number(shelter.capacity),
            contactNumber: shelter.contactNumber,
            facilities: shelter.facilities,
            status: shelter.status,
            locationId: shelter.locationId,
          }),
        });
        setMessage(`Shelter ${updated.id} updated.`);
        shelters.reload();
        return;
      }
      const location = await createLocation();
      const created = await api<Shelter>("/api/v1/shelters", {
        method: "POST",
        body: JSON.stringify({
          ...shelter,
          capacity: Number(shelter.capacity),
          status: "OPEN",
          locationId: location.id,
          latitude: Number(place.latitude),
          longitude: Number(place.longitude),
          address: place.address,
          district: place.district,
          province: place.province,
        }),
      });
      setMessage(`Shelter ${created.id} is open. Nearby shelter search uses the map radius.`);
      shelters.reload();
    });
  }

  async function checkIn(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const created = await api<{ id: string }>("/api/v1/shelter-residents", {
        method: "POST",
        body: JSON.stringify({
          shelterId: stay.shelterId,
          victimRequestId: stay.victimRequestId,
          name: stay.name,
          peopleCount: Number(stay.peopleCount),
        }),
      });
      setMessage(`Stay ${created.id} checked in. Occupancy is owned by the server.`);
      shelters.reload();
    });
  }

  return (
    <PageLayout>
      <SectionTabs
        label="Situation sections"
        value={visibleTab}
        onChange={(item) => {
          const next = new URLSearchParams(params);
          next.set("tab", item);
          setParams(next, { replace: true });
        }}
        tabs={tabs.map((item) => ({
          id: item,
          label: item === "disasters" ? "Disasters" : item === "people" ? "People" : item === "rescue" ? "Rescue" : "Shelters",
        }))}
      />
      {error && <p className="text-sm text-red-600">{error}</p>}
      {message && <p className={successTextClass}>{message}</p>}

      {visibleTab === "disasters" && (
        <>
        <Panel title="Disasters and affected areas">
          <AsyncNotice loading={disasters.loading} error={disasters.error} empty={(disasters.data ?? []).length === 0} emptyText="No disasters are registered.">
            <RecordList
              selectedId={selectedDisasterId}
              onSelect={(id) => {
                const row = (disasters.data ?? []).find((item) => item.id === id);
                if (row) {
                  chooseDisaster(row);
                }
              }}
              rows={(disasters.data ?? []).map((row) => {
                const next = nextDisasterStatus[row.status ?? ""] ?? [];
                return {
                  id: row.id,
                  title: `${label(row.disasterType)} · ${label(row.status)}`,
                  detail: `${row.description} · ${row.id}`,
                  columns: [
                    { label: "Name", value: label(row.disasterType) },
                    { label: "Status", value: label(row.status) },
                    { label: "Severity", value: label(row.severity) },
                    { label: "Start", value: when(row.startTime) },
                    { label: "Id", value: row.id },
                    { label: "Description", value: row.description },
                  ],
                  actions: staff ? (
                    <TableActions>
                      {next.map((status) => (
                        <TableActionButton key={status} action={status} onClick={() => advanceDisaster(row, status)} />
                      ))}
                      {next.length === 0 && <span className="text-xs text-slate-400">-</span>}
                    </TableActions>
                  ) : undefined,
                };
              })}
            />
          </AsyncNotice>
          {staff && (
            <>
              <PlaceFields place={place} setPlace={setPlace} />
              <form onSubmit={createDisaster} className="grid gap-3 md:grid-cols-3">
                <Field label="Type">
                  <select className={inputClass} value={disaster.disasterType} onChange={(event) => setDisaster({ ...disaster, disasterType: event.target.value })}>
                    {emergencyTypes.map((type) => <option key={type} value={type}>{label(type)}</option>)}
                  </select>
                </Field>
                <Field label="Severity">
                  <EnumSelect value={disaster.severity} values={disasterSeverity} onChange={(severity) => setDisaster({ ...disaster, severity })} />
                </Field>
                <Field label="Start">
                  <input className={inputClass} type="datetime-local" value={disaster.startTime} onChange={(event) => setDisaster({ ...disaster, startTime: event.target.value })} required />
                </Field>
                <Field label="Description">
                  <input className={inputClass} value={disaster.description} onChange={(event) => setDisaster({ ...disaster, description: event.target.value })} required />
                </Field>
                <button className={`${buttonClass} self-end`} type="submit">{editingDisasterId ? "Update disaster" : "Register disaster"}</button>
                {editingDisasterId && <button type="button" className={quietButtonClass} onClick={() => { setEditingDisasterId(""); setDisaster({ disasterType: "FLOOD", description: "", startTime: "", severity: "HIGH", status: "ACTIVE", locationId: "" }); }}>New disaster</button>}
              </form>
              <form onSubmit={createZone} className="grid gap-3 md:grid-cols-3">
                <Field label="Zone name"><input className={inputClass} value={zone.zoneName} onChange={(event) => setZone({ ...zone, zoneName: event.target.value })} required /></Field>
                <IdSelect
                  label="Disaster"
                  value={zone.disasterEventId}
                  onChange={(id) => {
                    const row = (disasters.data ?? []).find((item) => item.id === id);
                    if (row) {
                      chooseDisaster(row);
                    } else {
                      setZone((current) => ({ ...current, disasterEventId: id }));
                    }
                  }}
                  options={(disasters.data ?? []).map((row) => ({
                    id: row.id,
                    label: `${label(row.disasterType)} · ${row.description || label(row.status)}`,
                    fields: [
                      { label: "Id", value: row.id },
                      { label: "Type", value: row.disasterType },
                      { label: "Status", value: row.status ?? "" },
                      { label: "Description", value: row.description },
                    ],
                  }))}
                />
                <IdSelect
                  label="Location"
                  value={zone.locationId}
                  onChange={(id) => setZone({ ...zone, locationId: id })}
                  options={(places.data ?? []).map((row) => ({
                    id: row.id,
                    label: [row.address, row.district].filter(Boolean).join(", ") || row.id,
                    fields: [
                      { label: "Id", value: row.id },
                      { label: "Address", value: row.address ?? "" },
                      { label: "District", value: row.district ?? "" },
                      { label: "Province", value: row.province ?? "" },
                    ],
                  }))}
                />
                <Field label="Affected population"><input className={inputClass} value={zone.affectedPopulation} onChange={(event) => setZone({ ...zone, affectedPopulation: event.target.value })} /></Field>
                <Field label="Vulnerability">
                  <EnumSelect value={zone.vulnerabilityLevel} values={vulnerabilityLevel} onChange={(vulnerabilityLevel) => setZone({ ...zone, vulnerabilityLevel })} />
                </Field>
                <button className={`${buttonClass} self-end`} type="submit">Register affected zone</button>
              </form>
            </>
          )}
        </Panel>
        <ZoneBoard staff={staff} disasters={disasters.data ?? []} focusedId={focusedZoneId} onRefresh={disasters.reload} />
        </>
      )}

      {visibleTab === "people" && (
        <Panel title="People and households">
          {!staff && <p className="text-sm text-slate-500">Officers register people against an existing victim request. People do not receive a login.</p>}
          {staff && (
            <>
              <form onSubmit={addPerson} className="grid gap-3 md:grid-cols-4">
                <IdSelect
                  label="Victim request"
                  value={personForm.requestId}
                  onChange={(id) => chooseRequest(id, "person")}
                  options={(requests.data ?? []).map((row) => ({
                    id: row.id,
                    label: `${row.contactName || row.emergencyType} · ${row.status}`,
                    fields: [
                      { label: "Id", value: row.id },
                      { label: "Name", value: row.contactName ?? "" },
                      { label: "Phone", value: row.contactNumber ?? "" },
                      { label: "People", value: row.numberOfPeople != null ? String(row.numberOfPeople) : "" },
                      { label: "District", value: row.district ?? "" },
                    ],
                  }))}
                />
                <Field label="Name"><input className={inputClass} value={personForm.name} onChange={(event) => setPersonForm({ ...personForm, name: event.target.value })} /></Field>
                <Field label="Phone"><input className={inputClass} value={personForm.phone} onChange={(event) => setPersonForm({ ...personForm, phone: event.target.value })} /></Field>
                <button className={`${buttonClass} self-end`} type="submit">Add person</button>
              </form>
              <form onSubmit={addHousehold} className="grid gap-3 md:grid-cols-3">
                <IdSelect
                  label="Person"
                  value={household.personId}
                  onChange={choosePerson}
                  options={linkedPeople.map((row) => ({
                    id: row.id,
                    label: row.name || row.id,
                    fields: [
                      { label: "Id", value: row.id },
                      { label: "Name", value: row.name ?? "" },
                      { label: "Phone", value: row.phone ?? "" },
                    ],
                  }))}
                />
                <Field label="Household">
                  <EnumSelect value={household.type} values={householdType} onChange={(type) => setHousehold({ ...household, type })} />
                </Field>
                <button className={`${buttonClass} self-end`} type="submit">Create household</button>
              </form>
            </>
          )}
        </Panel>
      )}

      {visibleTab === "rescue" && (
        <Panel title="Rescue teams and missions">
          {!staff && <p className="text-sm text-slate-500">Rescue assignments are staff operations.</p>}
          {staff && (
            <>
              <form onSubmit={addTeam} className="grid gap-3 md:grid-cols-3">
                <Field label="Team"><input className={inputClass} value={team.teamName} onChange={(event) => setTeam({ ...team, teamName: event.target.value })} required /></Field>
                <Field label="Organization"><input className={inputClass} value={team.organization} onChange={(event) => setTeam({ ...team, organization: event.target.value })} required /></Field>
                <Field label="Phone"><input className={inputClass} value={team.phone} onChange={(event) => setTeam({ ...team, phone: event.target.value })} required /></Field>
                <Field label="Type">
                  <EnumSelect value={team.teamType} values={teamType} onChange={(next) => setTeam({ ...team, teamType: next })} />
                </Field>
                <Field label="Capacity"><input className={inputClass} type="number" min={1} value={team.capacity} onChange={(event) => setTeam({ ...team, capacity: event.target.value })} required /></Field>
                <button className={`${buttonClass} self-end`} type="submit">{editingTeamId ? "Update team" : "Register team"}</button>
              </form>
              <AsyncNotice loading={teams.loading} error={teams.error} empty={(teams.data ?? []).length === 0} emptyText="No rescue teams are registered.">
                <RecordList
                  selectedId={editingTeamId}
                  onSelect={(id) => {
                    const row = (teams.data ?? []).find((item) => item.id === id);
                    if (row) {
                      chooseTeam(row);
                    }
                  }}
                  rows={(teams.data ?? []).map((row) => ({
                    id: row.id,
                    title: row.teamName,
                    detail: `${row.teamType} · ${row.id}`,
                    columns: [
                      { label: "Name", value: row.teamName },
                      { label: "Type", value: label(row.teamType) },
                      { label: "Organization", value: row.organization || "-" },
                      { label: "Phone", value: row.phone || "-" },
                      { label: "Capacity", value: row.capacity != null ? String(row.capacity) : "-" },
                      { label: "Status", value: row.available === false ? "Unavailable" : "Available" },
                      { label: "Id", value: row.id },
                    ],
                  }))}
                />
              </AsyncNotice>
              <form onSubmit={addMission} className="grid gap-3 md:grid-cols-3">
                <IdSelect label="Team" value={mission.rescueTeamId} onChange={(id) => { const row = (teams.data ?? []).find((item) => item.id === id); if (row) { chooseTeam(row); } else { setMission((current) => ({ ...current, rescueTeamId: id })); } }} options={(teams.data ?? []).map((row) => ({ id: row.id, label: row.teamName, fields: [{ label: "Id", value: row.id }, { label: "Type", value: row.teamType }, { label: "Phone", value: row.phone ?? "" }] }))} />
                <IdSelect label="Victim request" value={mission.victimRequestId} onChange={(id) => chooseRequest(id, "mission")} options={(requests.data ?? []).map((row) => ({ id: row.id, label: `${row.contactName || row.emergencyType} · ${row.status}`, fields: [{ label: "Id", value: row.id }, { label: "Name", value: row.contactName ?? "" }, { label: "District", value: row.district ?? "" }] }))} />
                <Field label="Notes"><input className={inputClass} value={mission.notes} onChange={(event) => setMission({ ...mission, notes: event.target.value })} /></Field>
                <button className={buttonClass} type="submit">Assign mission</button>
              </form>
              <AsyncNotice loading={missions.loading} error={missions.error} empty={(missions.data ?? []).length === 0} emptyText="No rescue missions are assigned.">
                <RecordList
                  selectedId={update.rescueMissionId}
                  onSelect={(id) => {
                    const row = (missions.data ?? []).find((item) => item.id === id);
                    if (row) {
                      setUpdate({ rescueMissionId: row.id, message: row.notes ?? "" });
                      setMission({ rescueTeamId: row.rescueTeamId, victimRequestId: row.victimRequestId, notes: row.notes ?? "" });
                    }
                  }}
                  rows={(missions.data ?? []).map((row) => {
                    const team = (teams.data ?? []).find((item) => item.id === row.rescueTeamId);
                    const request = (requests.data ?? []).find((item) => item.id === row.victimRequestId);
                    const next = nextRescueStatus[row.status] ?? [];
                    return {
                      id: row.id,
                      title: label(row.status),
                      detail: `Team ${row.rescueTeamId} · request ${row.victimRequestId}`,
                      columns: [
                        { label: "Status", value: label(row.status) },
                        { label: "Team", value: team?.teamName || row.rescueTeamId },
                        { label: "Request", value: request?.contactName || row.victimRequestId },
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
              </AsyncNotice>
              <form onSubmit={addUpdate} className="grid gap-3 md:grid-cols-3">
                <IdSelect label="Mission" value={update.rescueMissionId} onChange={(id) => { const row = (missions.data ?? []).find((item) => item.id === id); setUpdate({ rescueMissionId: id, message: row?.notes ?? update.message }); }} options={(missions.data ?? []).map((row) => ({ id: row.id, label: `${row.status} · ${row.id.slice(0, 8)}`, fields: [{ label: "Id", value: row.id }, { label: "Team", value: row.rescueTeamId }, { label: "Request", value: row.victimRequestId }] }))} />
                <Field label="Update"><input className={inputClass} value={update.message} onChange={(event) => setUpdate({ ...update, message: event.target.value })} required /></Field>
                <button className={`${buttonClass} self-end`} type="submit">Post update</button>
              </form>
            </>
          )}
        </Panel>
      )}

      {visibleTab === "shelters" && (
        <Panel title="Shelters">
          <AvailableShelters />
          <AsyncNotice loading={shelters.loading} error={shelters.error} empty={(shelters.data ?? []).length === 0} emptyText="No shelters are registered.">
            <RecordList
              selectedId={selectedShelterId}
              onSelect={(id) => {
                setShelterHistoryId(id);
                setEditingShelterId(id);
                const row = (shelters.data ?? []).find((item) => item.id === id);
                if (row && staff) {
                  chooseShelter(row);
                }
              }}
              rows={(shelters.data ?? []).map((row) => {
                const next = nextShelterStatus[row.status ?? ""] ?? [];
                return {
                  id: row.id,
                  title: `${row.name} · ${row.status ?? "status not set"}`,
                  detail: `Capacity ${row.capacity}`,
                  columns: [
                    { label: "Name", value: row.name },
                    { label: "Status", value: label(row.status) },
                    { label: "Capacity", value: String(row.capacity) },
                    { label: "Free", value: row.availableCapacity != null ? String(row.availableCapacity) : "-" },
                    { label: "Contact", value: row.contactNumber || "-" },
                    { label: "Facilities", value: row.facilities || "-" },
                    { label: "Id", value: row.id },
                  ],
                  actions: staff ? (
                    <TableActions>
                      {next.map((status) => (
                        <TableActionButton key={status} action={status} onClick={() => changeShelter(row, status)} />
                      ))}
                      <TableActionButton action="History" onClick={() => setShelterHistoryId(row.id)} />
                    </TableActions>
                  ) : (
                    <TableActions>
                      <TableActionButton action="History" onClick={() => setShelterHistoryId(row.id)} />
                    </TableActions>
                  ),
                };
              })}
            />
          </AsyncNotice>
          {staff && (
            <>
              <PlaceFields place={place} setPlace={setPlace} />
              <form onSubmit={addShelter} className="grid gap-3 md:grid-cols-3">
                <Field label="Name"><input className={inputClass} value={shelter.name} onChange={(event) => setShelter({ ...shelter, name: event.target.value })} required /></Field>
                <Field label="Capacity"><input className={inputClass} type="number" min={0} value={shelter.capacity} onChange={(event) => setShelter({ ...shelter, capacity: event.target.value })} required /></Field>
                <Field label="Contact"><input className={inputClass} value={shelter.contactNumber} onChange={(event) => setShelter({ ...shelter, contactNumber: event.target.value })} required /></Field>
                <Field label="Facilities"><input className={inputClass} value={shelter.facilities} onChange={(event) => setShelter({ ...shelter, facilities: event.target.value })} /></Field>
                <button className={`${buttonClass} self-end`} type="submit">{editingShelterId ? "Update shelter" : "Register shelter"}</button>
              </form>
              <form onSubmit={checkIn} className="grid gap-3 md:grid-cols-4">
                <IdSelect label="Shelter" value={stay.shelterId} onChange={(id) => { const row = (shelters.data ?? []).find((item) => item.id === id); if (row) { chooseShelter(row); } else { setStay((current) => ({ ...current, shelterId: id })); } }} options={(shelters.data ?? []).map((row) => ({ id: row.id, label: row.name, fields: [{ label: "Id", value: row.id }, { label: "Status", value: row.status ?? "" }, { label: "Capacity", value: String(row.capacity) }, { label: "Contact", value: row.contactNumber ?? "" }] }))} />
                <IdSelect label="Victim request" value={stay.victimRequestId} onChange={(id) => chooseRequest(id, "stay")} options={(requests.data ?? []).map((row) => ({ id: row.id, label: `${row.contactName || row.emergencyType} · ${row.status}`, fields: [{ label: "Id", value: row.id }, { label: "Name", value: row.contactName ?? "" }, { label: "People", value: row.numberOfPeople != null ? String(row.numberOfPeople) : "" }] }))} />
                <Field label="Name"><input className={inputClass} value={stay.name} onChange={(event) => setStay({ ...stay, name: event.target.value })} /></Field>
                <Field label="People"><input className={inputClass} type="number" min={1} value={stay.peopleCount} onChange={(event) => setStay({ ...stay, peopleCount: event.target.value })} required /></Field>
                <button className={buttonClass} type="submit">Check in</button>
              </form>
            </>
          )}
          {visibleShelterHistoryId && (
            <>
              {shelterHistory.error && <p className="text-sm text-red-600">{shelterHistory.error}</p>}
              <RecordList rows={(shelterHistory.data ?? []).map((row) => ({
                id: row.id,
                title: label(row.eventType),
                detail: row.message || "",
                columns: [
                  { label: "Event", value: label(row.eventType) },
                  { label: "Detail", value: row.message || "-" },
                  { label: "When", value: when(row.createdAt) },
                ],
              }))} />
              {!shelterHistory.loading && !shelterHistory.error && (shelterHistory.data ?? []).length === 0 && (
                <p className="text-sm text-slate-500">This shelter has no history yet.</p>
              )}
            </>
          )}
        </Panel>
      )}
      {staff && visibleTab !== "disasters" && (
        <StaffTools
          tab={visibleTab}
          disasters={disasters.data ?? []}
          shelters={shelters.data ?? []}
          onRefresh={() => {
            disasters.reload();
            shelters.reload();
            teams.reload();
            missions.reload();
          }}
        />
      )}
    </PageLayout>
  );
}

function AvailableShelters() {
  const [district, setDistrict] = useState("");
  const [people, setPeople] = useState("");
  const [rows, setRows] = useState<Shelter[] | null>(null);
  const [error, setError] = useState("");
  useAnnounce(error);

  async function search(event: FormEvent) {
    event.preventDefault();
    const params = new URLSearchParams();
    if (district) params.set("district", district);
    if (people) params.set("people", people);
    try {
      setRows(await api<Shelter[]>(`/api/v1/shelters/available?${params.toString()}`));
      setError("");
    } catch (reason) {
      setRows(null);
      setError(reason instanceof Error ? reason.message : "Shelter search failed");
    }
  }

  return (
    <form onSubmit={search} className="grid gap-3 md:grid-cols-3">
      <Field label="District">
        <select className={inputClass} value={district} onChange={(event) => setDistrict(event.target.value)}>
          <option value="">Any district</option>
          {districts.map((item) => <option key={item}>{item}</option>)}
        </select>
      </Field>
      <Field label="People"><input className={inputClass} type="number" min={1} value={people} onChange={(event) => setPeople(event.target.value)} /></Field>
      <button className={`${buttonClass} self-end`} type="submit">Find space</button>
      {error && <p className="text-sm text-red-600 md:col-span-3">{error}</p>}
      {rows && rows.length === 0 && <p className="text-sm text-slate-500 md:col-span-3">No shelter has enough published space for that search.</p>}
      {rows && rows.length > 0 && (
        <div className="md:col-span-3">
          <RecordList rows={rows.map((row) => ({
            id: row.id,
            title: `${row.name} · ${row.status ?? "status not set"}`,
            detail: `${row.availableCapacity ?? "capacity not published"} free of ${row.capacity}`,
            columns: [
              { label: "Name", value: row.name },
              { label: "Status", value: label(row.status) },
              { label: "Capacity", value: String(row.capacity) },
              { label: "Free", value: row.availableCapacity != null ? String(row.availableCapacity) : "-" },
              { label: "Contact", value: row.contactNumber || "-" },
              { label: "Facilities", value: row.facilities || "-" },
              { label: "Id", value: row.id },
            ],
          }))} />
        </div>
      )}
    </form>
  );
}

function PlaceFields({
  place,
  setPlace,
}: {
  place: { latitude: string; longitude: string; address: string; district: string; province: string };
  setPlace: (value: { latitude: string; longitude: string; address: string; district: string; province: string }) => void;
}) {
  return (
    <div className="grid gap-3 md:grid-cols-3">
      <Field label="Latitude"><input className={inputClass} value={place.latitude} onChange={(event) => setPlace({ ...place, latitude: event.target.value })} required /></Field>
      <Field label="Longitude"><input className={inputClass} value={place.longitude} onChange={(event) => setPlace({ ...place, longitude: event.target.value })} required /></Field>
      <Field label="Address"><input className={inputClass} value={place.address} onChange={(event) => setPlace({ ...place, address: event.target.value })} required /></Field>
      <Field label="District">
        <select className={inputClass} value={place.district} onChange={(event) => setPlace({ ...place, district: event.target.value })} required>
          <option value="">Select a district</option>
          {districts.map((district) => <option key={district}>{district}</option>)}
        </select>
      </Field>
      <Field label="Province">
        <select className={inputClass} value={place.province} onChange={(event) => setPlace({ ...place, province: event.target.value })} required>
          <option value="">Select a province</option>
          {provinces.map((province) => <option key={province}>{province}</option>)}
        </select>
      </Field>
    </div>
  );
}
