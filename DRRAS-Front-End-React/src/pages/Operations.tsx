import { useState, type FormEvent } from "react";
import { useSearchParams } from "react-router-dom";
import StaffTools from "../components/operations/StaffTools";
import { AsyncNotice, buttonClass, Field, inputClass, Panel, RecordList, tabClass } from "../components/ui/FormBits";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { isStaff } from "../lib/roles";
import { districts, provinces } from "../lib/districts";
import { useQuery } from "../lib/useQuery";

type Disaster = { id: string; disasterType: string; description: string; status?: string };
type Shelter = { id: string; name: string; status?: string; capacity: number; availableCapacity?: number };
type Team = { id: string; teamName: string; teamType: string; available?: boolean };
type Mission = { id: string; status: string; rescueTeamId: string; victimRequestId: string };
type Person = { id: string; name?: string };
type Household = { id: string; type: string };

const emergencyTypes = ["FLOOD", "LANDSLIDE", "EARTHQUAKE", "FIRE", "STORM", "TSUNAMI", "OTHER"];
const teamTypes = ["MEDICAL", "FIRE_RESCUE", "POLICE", "MILITARY", "VOLUNTEER", "NGO"];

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
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [place, setPlace] = useState({ latitude: "", longitude: "", address: "", district: "", province: "" });
  const [disaster, setDisaster] = useState({ disasterType: "FLOOD", description: "", startTime: "", severity: "HIGH", status: "ACTIVE" });
  const [zone, setZone] = useState({ zoneName: "", disasterEventId: "", locationId: "", affectedPopulation: "", vulnerabilityLevel: "HIGH" });
  const [personForm, setPersonForm] = useState({ requestId: "", name: "", phone: "" });
  const [household, setHousehold] = useState({ type: "FAMILY", personId: "" });
  const [team, setTeam] = useState({ teamName: "", organization: "", phone: "", teamType: "MEDICAL", capacity: "4" });
  const [mission, setMission] = useState({ rescueTeamId: "", victimRequestId: "", notes: "" });
  const [update, setUpdate] = useState({ rescueMissionId: "", message: "" });
  const [shelter, setShelter] = useState({ name: "", capacity: "50", contactNumber: "", facilities: "" });
  const [stay, setStay] = useState({ shelterId: "", victimRequestId: "", name: "", peopleCount: "1" });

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
      await api("/api/v1/rescue-teams", {
        method: "POST",
        body: JSON.stringify({ ...team, capacity: Number(team.capacity), available: true }),
      });
      setMessage("Rescue team recorded.");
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

  async function addShelter(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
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
    <div className="space-y-6">
      <div className="flex flex-wrap gap-2" role="tablist" aria-label="Situation sections">
        {tabs.map((item) => (
          <button
            key={item}
            type="button"
            role="tab"
            aria-selected={visibleTab === item}
            className={tabClass(visibleTab === item)}
            onClick={() => {
              const next = new URLSearchParams(params);
              next.set("tab", item);
              setParams(next, { replace: true });
            }}
          >
            {item === "disasters" ? "Disasters" : item === "people" ? "People" : item === "rescue" ? "Rescue" : "Shelters"}
          </button>
        ))}
      </div>
      {error && <p className="text-sm text-red-600">{error}</p>}
      {message && <p className="text-sm text-emerald-700">{message}</p>}

      {visibleTab === "disasters" && (
        <Panel title="Disasters and affected areas">
          <AsyncNotice loading={disasters.loading} error={disasters.error} empty={(disasters.data ?? []).length === 0} emptyText="No disasters are registered.">
            <RecordList rows={(disasters.data ?? []).map((row) => ({
              id: row.id,
              title: `${row.disasterType} · ${row.status ?? "status not set"}`,
              detail: `${row.description} · ${row.id}`,
            }))} />
          </AsyncNotice>
          {staff && (
            <>
              <PlaceFields place={place} setPlace={setPlace} />
              <form onSubmit={createDisaster} className="grid gap-3 md:grid-cols-3">
                <Field label="Type">
                  <select className={inputClass} value={disaster.disasterType} onChange={(event) => setDisaster({ ...disaster, disasterType: event.target.value })}>
                    {emergencyTypes.map((type) => <option key={type}>{type}</option>)}
                  </select>
                </Field>
                <Field label="Severity">
                  <select className={inputClass} value={disaster.severity} onChange={(event) => setDisaster({ ...disaster, severity: event.target.value })}>
                    <option>LOW</option><option>MEDIUM</option><option>HIGH</option>
                  </select>
                </Field>
                <Field label="Start">
                  <input className={inputClass} type="datetime-local" value={disaster.startTime} onChange={(event) => setDisaster({ ...disaster, startTime: event.target.value })} required />
                </Field>
                <Field label="Description">
                  <input className={inputClass} value={disaster.description} onChange={(event) => setDisaster({ ...disaster, description: event.target.value })} required />
                </Field>
                <button className={`${buttonClass} self-end`} type="submit">Register disaster</button>
              </form>
              <form onSubmit={createZone} className="grid gap-3 md:grid-cols-3">
                <Field label="Zone name"><input className={inputClass} value={zone.zoneName} onChange={(event) => setZone({ ...zone, zoneName: event.target.value })} required /></Field>
                <Field label="Disaster id"><input className={inputClass} value={zone.disasterEventId} onChange={(event) => setZone({ ...zone, disasterEventId: event.target.value })} required /></Field>
                <Field label="Location id"><input className={inputClass} value={zone.locationId} onChange={(event) => setZone({ ...zone, locationId: event.target.value })} required /></Field>
                <Field label="Affected population"><input className={inputClass} value={zone.affectedPopulation} onChange={(event) => setZone({ ...zone, affectedPopulation: event.target.value })} /></Field>
                <Field label="Vulnerability">
                  <select className={inputClass} value={zone.vulnerabilityLevel} onChange={(event) => setZone({ ...zone, vulnerabilityLevel: event.target.value })}>
                    <option>LOW</option><option>MEDIUM</option><option>HIGH</option>
                  </select>
                </Field>
                <button className={`${buttonClass} self-end`} type="submit">Register affected zone</button>
              </form>
            </>
          )}
        </Panel>
      )}

      {visibleTab === "people" && (
        <Panel title="People and households">
          {!staff && <p className="text-sm text-slate-500">Officers register people against an existing victim request. People do not receive a login.</p>}
          {staff && (
            <>
              <form onSubmit={addPerson} className="grid gap-3 md:grid-cols-4">
                <Field label="Victim request id"><input className={inputClass} value={personForm.requestId} onChange={(event) => setPersonForm({ ...personForm, requestId: event.target.value })} required /></Field>
                <Field label="Name"><input className={inputClass} value={personForm.name} onChange={(event) => setPersonForm({ ...personForm, name: event.target.value })} /></Field>
                <Field label="Phone"><input className={inputClass} value={personForm.phone} onChange={(event) => setPersonForm({ ...personForm, phone: event.target.value })} /></Field>
                <button className={`${buttonClass} self-end`} type="submit">Add person</button>
              </form>
              <form onSubmit={addHousehold} className="grid gap-3 md:grid-cols-3">
                <Field label="Person id"><input className={inputClass} value={household.personId} onChange={(event) => setHousehold({ ...household, personId: event.target.value })} required /></Field>
                <Field label="Household">
                  <select className={inputClass} value={household.type} onChange={(event) => setHousehold({ ...household, type: event.target.value })}>
                    <option>FAMILY</option>
                    <option>SINGLE_PERSON</option>
                  </select>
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
                  <select className={inputClass} value={team.teamType} onChange={(event) => setTeam({ ...team, teamType: event.target.value })}>
                    {teamTypes.map((type) => <option key={type}>{type}</option>)}
                  </select>
                </Field>
                <Field label="Capacity"><input className={inputClass} type="number" min={1} value={team.capacity} onChange={(event) => setTeam({ ...team, capacity: event.target.value })} required /></Field>
                <button className={`${buttonClass} self-end`} type="submit">Register team</button>
              </form>
              <AsyncNotice loading={teams.loading} error={teams.error} empty={(teams.data ?? []).length === 0} emptyText="No rescue teams are registered.">
                <RecordList rows={(teams.data ?? []).map((row) => ({ id: row.id, title: row.teamName, detail: `${row.teamType} · ${row.available ? "available" : "unavailable"} · ${row.id}` }))} />
              </AsyncNotice>
              <form onSubmit={addMission} className="grid gap-3 md:grid-cols-3">
                <Field label="Team id"><input className={inputClass} value={mission.rescueTeamId} onChange={(event) => setMission({ ...mission, rescueTeamId: event.target.value })} required /></Field>
                <Field label="Victim request id"><input className={inputClass} value={mission.victimRequestId} onChange={(event) => setMission({ ...mission, victimRequestId: event.target.value })} required /></Field>
                <Field label="Notes"><input className={inputClass} value={mission.notes} onChange={(event) => setMission({ ...mission, notes: event.target.value })} /></Field>
                <button className={buttonClass} type="submit">Assign mission</button>
              </form>
              <AsyncNotice loading={missions.loading} error={missions.error} empty={(missions.data ?? []).length === 0} emptyText="No rescue missions are assigned.">
                <RecordList rows={(missions.data ?? []).map((row) => ({ id: row.id, title: row.status, detail: `Team ${row.rescueTeamId} · request ${row.victimRequestId}` }))} />
              </AsyncNotice>
              <form onSubmit={addUpdate} className="grid gap-3 md:grid-cols-3">
                <Field label="Mission id"><input className={inputClass} value={update.rescueMissionId} onChange={(event) => setUpdate({ ...update, rescueMissionId: event.target.value })} required /></Field>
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
            <RecordList rows={(shelters.data ?? []).map((row) => ({
              id: row.id,
              title: `${row.name} · ${row.status ?? "status not set"}`,
              detail: `Capacity ${row.capacity} · free ${row.availableCapacity ?? "not published"} · ${row.id}`,
            }))} />
          </AsyncNotice>
          {staff && (
            <>
              <PlaceFields place={place} setPlace={setPlace} />
              <form onSubmit={addShelter} className="grid gap-3 md:grid-cols-3">
                <Field label="Name"><input className={inputClass} value={shelter.name} onChange={(event) => setShelter({ ...shelter, name: event.target.value })} required /></Field>
                <Field label="Capacity"><input className={inputClass} type="number" min={0} value={shelter.capacity} onChange={(event) => setShelter({ ...shelter, capacity: event.target.value })} required /></Field>
                <Field label="Contact"><input className={inputClass} value={shelter.contactNumber} onChange={(event) => setShelter({ ...shelter, contactNumber: event.target.value })} required /></Field>
                <Field label="Facilities"><input className={inputClass} value={shelter.facilities} onChange={(event) => setShelter({ ...shelter, facilities: event.target.value })} /></Field>
                <button className={`${buttonClass} self-end`} type="submit">Register shelter</button>
              </form>
              <form onSubmit={checkIn} className="grid gap-3 md:grid-cols-4">
                <Field label="Shelter id"><input className={inputClass} value={stay.shelterId} onChange={(event) => setStay({ ...stay, shelterId: event.target.value })} required /></Field>
                <Field label="Victim request id"><input className={inputClass} value={stay.victimRequestId} onChange={(event) => setStay({ ...stay, victimRequestId: event.target.value })} required /></Field>
                <Field label="Name"><input className={inputClass} value={stay.name} onChange={(event) => setStay({ ...stay, name: event.target.value })} /></Field>
                <Field label="People"><input className={inputClass} type="number" min={1} value={stay.peopleCount} onChange={(event) => setStay({ ...stay, peopleCount: event.target.value })} required /></Field>
                <button className={buttonClass} type="submit">Check in</button>
              </form>
            </>
          )}
        </Panel>
      )}
      {staff && (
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
    </div>
  );
}

function AvailableShelters() {
  const [district, setDistrict] = useState("");
  const [people, setPeople] = useState("");
  const [rows, setRows] = useState<Shelter[] | null>(null);
  const [error, setError] = useState("");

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
