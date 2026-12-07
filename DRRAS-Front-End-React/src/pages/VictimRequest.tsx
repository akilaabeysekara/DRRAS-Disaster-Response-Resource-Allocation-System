import { useCallback, useMemo, useRef, useState, type FormEvent } from "react";
import LeafletMap, { type MapMarker } from "../components/map/LeafletMap";
import RequestTools from "../components/requests/RequestTools";
import { AsyncNotice, buttonClass, Field, inputClass, Panel, RecordList, textareaClass } from "../components/ui/FormBits";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { isAdmin, isStaff } from "../lib/roles";
import { useQuery } from "../lib/useQuery";
import { districts, placeFromPoint, provinces } from "../lib/districts";
import { lookupMapAddress } from "../lib/mapAddress";
import { victimLocationBody, type LocationSource } from "../lib/victimLocation";

type Disaster = { id: string; disasterType: string; description: string; status?: string };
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
  disasterEventId: string;
  locationAccuracy?: string;
  latitude?: number;
  longitude?: number;
  district?: string;
  province?: string;
};

function nextStatuses(status: string): string[] {
  if (status === "PENDING") return ["ASSIGNED", "CANCELLED"];
  if (status === "ASSIGNED") return ["IN_PROGRESS", "CANCELLED"];
  if (status === "IN_PROGRESS") return ["COMPLETED", "CANCELLED"];
  return [];
}

const emergencyTypes = ["FLOOD", "LANDSLIDE", "EARTHQUAKE", "FIRE", "STORM", "TSUNAMI", "OTHER"];
const assistanceTypes = ["MEDICAL", "BASIC_NEEDS", "SHELTER", "EVACUATION", "RESCUE", "TRANSPORT", "OTHER"];
const conditions = ["STABLE", "INJURED", "CRITICAL", "DECEASED"];

export default function VictimRequest() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const admin = isAdmin(session?.role);
  const disasters = useQuery<Disaster[]>("/api/v1/disaster-events");
  const requests = useQuery<RequestRow[]>(staff ? "/api/v1/victim-requests" : null);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const [pending, setPending] = useState(false);
  const [selected, setSelected] = useState<{ latitude: number; longitude: number } | null>(null);
  const [form, setForm] = useState({
    emergencyType: "FLOOD",
    assistanceType: "RESCUE",
    condition: "INJURED",
    description: "",
    numberOfPeople: "1",
    contactName: "",
    contactNumber: "",
    address: "",
    district: "",
    province: "",
    accuracy: "EXACT",
    source: "MANUAL_MAP" as LocationSource | "",
  });

  const addressRequest = useRef(0);

  const applyPoint = useCallback((latitude: number, longitude: number, source: LocationSource) => {
    const requestId = addressRequest.current + 1;
    addressRequest.current = requestId;
    const place = placeFromPoint(latitude, longitude);
    setSelected({ latitude, longitude });
    setForm((current) => ({
      ...current,
      source,
      accuracy: source === "DEVICE_GPS" || current.accuracy === "UNKNOWN" || current.accuracy === "DISASTER_AREA"
        ? "EXACT"
        : current.accuracy,
      district: place?.district ?? "",
      province: place?.province ?? "",
      address: place ? `${place.district}, ${place.province}` : "",
    }));
    setNotice(place ? "Reading the road and GN division from the map…" : "");
    setError(place ? "" : "That point is outside Sri Lanka's districts. Choose a district and province.");
    lookupMapAddress(latitude, longitude)
      .then((result) => {
        if (addressRequest.current !== requestId) {
          return;
        }
        setForm((current) => ({
          ...current,
          address: result.address || current.address,
          district: result.district || current.district,
          province: result.province || current.province,
        }));
        setNotice("");
      })
      .catch(() => {
        if (addressRequest.current !== requestId) {
          return;
        }
        setNotice("");
        setError("The road and GN division could not be read. The address can be edited.");
      });
  }, []);

  const onSelect = useCallback((latitude: number, longitude: number) => {
    applyPoint(latitude, longitude, "MANUAL_MAP");
  }, [applyPoint]);

  const markers = useMemo<MapMarker[]>(() => [], []);

  async function useDeviceGps() {
    setError("");
    if (!navigator.geolocation) {
      setError("This browser does not provide device GPS.");
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (position) => applyPoint(position.coords.latitude, position.coords.longitude, "DEVICE_GPS"),
      () => setError("Device GPS was not available. Select the location on the map."),
    );
  }

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setError("");
    setNotice("");
    setPending(true);
    try {
      const location = victimLocationBody({
        accuracy: staff ? form.accuracy as "EXACT" | "APPROXIMATE" | "UNKNOWN" | "DISASTER_AREA" : "EXACT",
        source: form.source,
        latitude: selected ? String(selected.latitude) : "",
        longitude: selected ? String(selected.longitude) : "",
      });
      const registered = (disasters.data ?? []).find((disaster) =>
        disaster.disasterType === form.emergencyType
        && (!disaster.status || disaster.status === "ACTIVE" || disaster.status === "CONTAINED"));
      if (!registered) {
        throw new Error(disasters.error
          ? "Disaster records could not be loaded."
          : `No ${form.emergencyType} disaster is registered yet.`);
      }
      const body = {
        ...location,
        disasterEventId: registered.id,
        emergencyType: form.emergencyType,
        assistanceType: form.assistanceType,
        condition: form.condition,
        description: form.description,
        numberOfPeople: Number(form.numberOfPeople),
        contactName: form.contactName || undefined,
        contactNumber: form.contactNumber || undefined,
        address: form.address || undefined,
        district: form.district || undefined,
        province: form.province || undefined,
        status: staff ? undefined : "PENDING",
      };
      const path = staff ? "/api/v1/victim-requests/emergency" : "/api/v1/victim-requests";
      const created = await api<{ id: string }>(path, { method: "POST", body: JSON.stringify(body) });
      setNotice(`Request ${created.id} was recorded. Priority remains a staff decision.`);
      requests.reload();
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Registration failed");
    } finally {
      setPending(false);
    }
  }

  async function updateStatus(row: RequestRow, status: string) {
    setError("");
    try {
      await api(`/api/v1/victim-requests/${row.id}`, {
        method: "PUT",
        body: JSON.stringify({
          emergencyType: row.emergencyType,
          assistanceType: row.assistanceType,
          description: row.description,
          numberOfPeople: row.numberOfPeople,
          condition: row.condition,
          contactName: row.contactName || undefined,
          contactNumber: row.contactNumber || undefined,
          disasterEventId: row.disasterEventId,
          status,
        }),
      });
      setNotice(`Request ${row.id} is now ${status}.`);
      requests.reload();
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Status update failed");
    }
  }

  return (
    <div className="space-y-6">
      {!admin && (
      <Panel title="Request help">
        <p className="text-sm text-slate-500">
          <span className="rounded bg-emerald-100 px-1.5 py-0.5 font-semibold text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300">
            Choose device GPS or click the map.
          </span>{" "}
          Public registration needs an exact point, a name, and a phone number. Staff can record an unknown or disaster-area location without a pin.
        </p>
        <form onSubmit={onSubmit} className="grid gap-4 md:grid-cols-2">
          <Field label="Disaster">
            <select className={inputClass} value={form.emergencyType} onChange={(event) => setForm({ ...form, emergencyType: event.target.value })}>
              {emergencyTypes.map((value) => <option key={value}>{value}</option>)}
            </select>
          </Field>
          <Field label="Assistance">
            <select className={inputClass} value={form.assistanceType} onChange={(event) => setForm({ ...form, assistanceType: event.target.value })}>
              {assistanceTypes.map((value) => <option key={value}>{value}</option>)}
            </select>
          </Field>
          <Field label="Condition">
            <select className={inputClass} value={form.condition} onChange={(event) => setForm({ ...form, condition: event.target.value })}>
              {conditions.map((value) => <option key={value}>{value}</option>)}
            </select>
          </Field>
          <Field label="People">
            <input className={inputClass} type="number" min={1} value={form.numberOfPeople} onChange={(event) => setForm({ ...form, numberOfPeople: event.target.value })} required />
          </Field>
          {staff && (
            <Field label="Location accuracy">
              <select className={inputClass} value={form.accuracy} onChange={(event) => setForm({ ...form, accuracy: event.target.value })}>
                <option>EXACT</option>
                <option>APPROXIMATE</option>
                <option>UNKNOWN</option>
                <option>DISASTER_AREA</option>
              </select>
            </Field>
          )}
          <Field label="Contact name">
            <input className={inputClass} value={form.contactName} onChange={(event) => setForm({ ...form, contactName: event.target.value })} required={!staff} />
          </Field>
          <Field label="Contact phone">
            <input className={inputClass} value={form.contactNumber} onChange={(event) => setForm({ ...form, contactNumber: event.target.value })} required={!staff} />
          </Field>
          <Field label="Description">
            <textarea className={textareaClass} value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} required />
          </Field>
          <Field label="Address">
            <input
              className={inputClass}
              value={form.address}
              placeholder="Road, GN division, district, province"
              onChange={(event) => setForm({ ...form, address: event.target.value })}
            />
          </Field>
          <Field label="District">
            <select className={inputClass} value={form.district} onChange={(event) => setForm({ ...form, district: event.target.value })}>
              <option value="">Select a district</option>
              {districts.map((district) => <option key={district}>{district}</option>)}
            </select>
          </Field>
          <Field label="Province">
            <select className={inputClass} value={form.province} onChange={(event) => setForm({ ...form, province: event.target.value })}>
              <option value="">Select a province</option>
              {provinces.map((province) => <option key={province}>{province}</option>)}
            </select>
          </Field>
          <div className="md:col-span-2 space-y-3">
            <div className="flex flex-wrap gap-2">
              <button type="button" className={buttonClass} onClick={useDeviceGps}>Use device GPS</button>
              <span className="self-center text-xs text-slate-500">
                {selected ? `${selected.latitude.toFixed(5)}, ${selected.longitude.toFixed(5)} (${form.source || "not chosen"})` : "No point selected"}
              </span>
            </div>
            <LeafletMap markers={markers} selected={selected} onSelect={onSelect} className="h-80 border border-slate-200 md:h-[28rem] dark:border-slate-700" />
          </div>
          {disasters.error && <p className="text-sm text-red-600 md:col-span-2">{disasters.error}</p>}
          {error && <p className="text-sm text-red-600 md:col-span-2">{error}</p>}
          {notice && <p className="text-sm text-emerald-700 md:col-span-2">{notice}</p>}
          <button className={buttonClass} disabled={pending} type="submit">{pending ? "Saving…" : "Register request"}</button>
        </form>
      </Panel>
      )}

      {admin && <RequestMap requests={requests.data ?? []} />}

      <Panel title={admin ? "Manage requests" : "Request queue"}>
        {!staff && <p className="text-sm text-slate-500">Sign in as an officer or administrator to read and update requests. Registration above stays available.</p>}
        {staff && (
          <AsyncNotice
            loading={requests.loading}
            error={requests.error}
            empty={(requests.data ?? []).length === 0}
            emptyText="No victim requests are recorded."
          >
            <RecordList
              rows={(requests.data ?? []).map((row) => ({
                id: row.id,
                title: `${row.emergencyType} · ${row.status} · ${row.priorityLevel ?? "unscored"}`,
                detail: `${row.numberOfPeople} people · ${row.condition} · ${row.district || "district not set"} · ${row.id}`,
              }))}
            />
            <div className="space-y-2">
              {(requests.data ?? []).map((row) => (
                <div key={row.id} className="flex flex-wrap items-center gap-2">
                  <span className="text-xs text-slate-500">{row.id}</span>
                  {nextStatuses(row.status).map((status) => (
                    <button key={status} type="button" className={buttonClass} onClick={() => updateStatus(row, status)}>
                      {status}
                    </button>
                  ))}
                </div>
              ))}
            </div>
          </AsyncNotice>
        )}
      </Panel>
      {staff && <RequestTools />}
    </div>
  );
}

type ZonePin = { id: string; zoneName: string; latitude: number; longitude: number; boundaryGeoJson?: string; effectiveRiskLevel?: string };
type ShelterPin = { id: string; latitude: number; longitude: number; status: string; availableBeds?: number };

function RequestMap({ requests }: { requests: RequestRow[] }) {
  const area = "?minLatitude=5.9&maxLatitude=9.9&minLongitude=79.6&maxLongitude=81.9";
  const zones = useQuery<ZonePin[]>(`/api/v1/geo-map/zones${area}`);
  const shelters = useQuery<ShelterPin[]>(`/api/v1/geo-map/shelters${area}`);
  const markers = useMemo<MapMarker[]>(() => {
    const next: MapMarker[] = [];
    requests.forEach((request) => {
      if (request.latitude == null || request.longitude == null) {
        return;
      }
      next.push({
        id: `request-${request.id}`,
        latitude: request.latitude,
        longitude: request.longitude,
        color: "#dc2626",
        label: `${request.emergencyType} · ${request.status} · ${request.priorityLevel ?? "unscored"} · ${request.numberOfPeople} people`,
      });
    });
    (zones.data ?? []).forEach((zone) => next.push({
      id: `zone-${zone.id}`,
      latitude: zone.latitude,
      longitude: zone.longitude,
      color: "#ea580c",
      label: `${zone.zoneName} · risk ${zone.effectiveRiskLevel ?? "UNASSESSED"}`,
      polygon: zone.boundaryGeoJson,
    }));
    (shelters.data ?? []).forEach((shelter) => next.push({
      id: `shelter-${shelter.id}`,
      latitude: shelter.latitude,
      longitude: shelter.longitude,
      color: "#059669",
      label: `Shelter ${shelter.status} · ${shelter.availableBeds ?? 0} beds free`,
    }));
    return next.filter((marker) => Number.isFinite(marker.latitude) && Number.isFinite(marker.longitude));
  }, [requests, zones.data, shelters.data]);

  return (
    <Panel title="Request map">
      <p className="text-sm text-slate-500">
        Red pins are located requests. Orange pins are affected zones and green pins are shelters. Registration is not part of this account.
      </p>
      {(zones.error || shelters.error) && <p className="text-sm text-red-600">{zones.error || shelters.error}</p>}
      <LeafletMap markers={markers} className="h-80 border border-slate-200 md:h-[28rem] dark:border-slate-700" />
    </Panel>
  );
}
