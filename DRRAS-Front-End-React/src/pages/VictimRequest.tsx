import { useCallback, useEffect, useMemo, useRef, useState, type FormEvent } from "react";
import { useSearchParams } from "react-router-dom";
import LeafletMap, { type MapMarker } from "../components/map/LeafletMap";
import { layerIsEnabled, legendItems, mapLayerStyle, requestMapLayers, sriLankaBoundsQuery } from "../components/map/mapLayers";
import RequestTools from "../components/requests/RequestTools";
import RequestTeamAssign from "../components/requests/RequestTeamAssign";
import { AsyncNotice, buttonClass, EnumSelect, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList, SectionTabs, successTextClass, TableActionButton, TableActions, textareaClass } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { assistanceType, emergencyType, label, locationAccuracy, nextRequestStatus, victimCondition } from "../lib/catalog";
import { useAnnounce } from "../lib/alerts";
import { isAdmin, isStaff } from "../lib/roles";
import { useSectionTab } from "../lib/sectionTab";
import { useMapLayers } from "../lib/useMapLayers";
import { useQuery } from "../lib/useQuery";
import { districts, placeFromPoint, provinces } from "../lib/districts";
import { readCurrentDeviceLocation } from "../lib/deviceLocation";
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

const unregisteredDisaster = "unregistered";

type RequestSection = "register" | "queue" | "team" | "map" | "tools";

export default function VictimRequest() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const admin = isAdmin(session?.role);
  const requestTabs: RequestSection[] = admin
    ? ["queue", "team", "map", "tools"]
    : staff
      ? ["register", "queue", "team", "tools"]
      : ["register", "queue"];
  const [tab, setTab] = useSectionTab(requestTabs, admin ? "queue" : "register");
  const [params] = useSearchParams();
  const focusedRequestId = params.get("id") ?? "";
  const disasters = useQuery<Disaster[]>("/api/v1/disaster-events/active");
  const requests = useQuery<RequestRow[]>(staff ? "/api/v1/victim-requests" : null);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const [pending, setPending] = useState(false);
  const [locating, setLocating] = useState(false);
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
    disasterEventId: "",
  });
  const [editingRequestId, setEditingRequestId] = useState("");
  useAnnounce(error || disasters.error, notice.startsWith("Reading ") ? "" : notice);

  const selectedRequestId = editingRequestId || (tab === "queue" ? focusedRequestId : "");

  const addressRequest = useRef(0);
  const mounted = useRef(true);
  useEffect(() => {
    mounted.current = true;
    return () => {
      mounted.current = false;
    };
  }, []);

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
    setLocating(true);
    const fix = await readCurrentDeviceLocation();
    if (!mounted.current) {
      return;
    }
    setLocating(false);
    if (!fix.ok) {
      setError(fix.message);
      return;
    }
    applyPoint(fix.latitude, fix.longitude, "DEVICE_GPS");
  }

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setError("");
    setNotice("");
    setPending(true);
    try {
      const reportingNew = form.disasterEventId === unregisteredDisaster;
      const accuracy = reportingNew
        ? (form.accuracy === "APPROXIMATE" ? "APPROXIMATE" : "EXACT")
        : (staff ? form.accuracy as "EXACT" | "APPROXIMATE" | "UNKNOWN" | "DISASTER_AREA" : "EXACT");
      const location = victimLocationBody({
        accuracy,
        source: form.source,
        latitude: selected ? String(selected.latitude) : "",
        longitude: selected ? String(selected.longitude) : "",
      });
      const registered = reportingNew
        ? undefined
        : (disasters.data ?? []).find((disaster) => disaster.id === form.disasterEventId)
          ?? (disasters.data ?? []).find((disaster) =>
            disaster.disasterType === form.emergencyType
            && (disaster.status === "ACTIVE" || disaster.status === "CONTAINED"));
      if (!reportingNew && !registered && !editingRequestId) {
        throw new Error(disasters.error
          ? "Disaster records could not be loaded."
          : `No ${form.emergencyType} disaster is registered yet. Choose Not registered yet.`);
      }
      const body = {
        ...location,
        disasterEventId: reportingNew ? undefined : (form.disasterEventId || registered?.id),
        registerNewDisaster: reportingNew || undefined,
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
      const recorded = reportingNew
        ? "The disaster is now on file for staff to confirm."
        : "Priority remains a staff decision.";
      if (editingRequestId && staff) {
        await api(`/api/v1/victim-requests/${editingRequestId}`, { method: "PUT", body: JSON.stringify({ ...body, status: "PENDING" }) });
        setNotice(`Request ${editingRequestId} updated. ${recorded}`);
        requests.reload();
        if (reportingNew) {
          disasters.reload();
        }
        return;
      }
      const path = staff ? "/api/v1/victim-requests/emergency" : "/api/v1/victim-requests";
      const created = await api<{ id: string }>(path, { method: "POST", body: JSON.stringify(body) });
      setNotice(`Request ${created.id} was recorded. ${recorded}`);
      requests.reload();
      if (reportingNew) {
        disasters.reload();
      }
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
      setNotice(`${row.contactName || label(row.emergencyType)} is now ${label(status)}.`);
      requests.reload();
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Status update failed");
    }
  }

  return (
    <PageLayout>
      <SectionTabs
        label="Request sections"
        value={tab}
        onChange={setTab}
        tabs={requestTabs.map((id) => ({
          id,
          label: id === "register" ? "Request" : id === "queue" ? "Queue" : id === "team" ? "Team" : id === "map" ? "Map" : "Tools",
        }))}
        />
      {tab === "register" && !session && (
        <p className="text-sm text-red-600 dark:text-red-400">
          Request Help works with a sign-in or without one. Send your name, phone number, and location now.
        </p>
      )}
      {error && <p className="text-sm text-red-600">{error}</p>}
      {notice && <p className={successTextClass}>{notice}</p>}
      {tab === "register" && !admin && (
      <Panel title="Request help">
        <p className="text-sm text-slate-500">
          <span className="rounded bg-sky-100 px-1.5 py-0.5 font-semibold text-sky-800 dark:bg-sky-950 dark:text-sky-300">
            Choose device GPS or click the map.
          </span>{" "}
          Request Help works with a sign-in or without one. Send an exact point, a name, and a phone number.
          {staff && " Staff can record an unknown or disaster-area location without a pin."}
        </p>
        <form onSubmit={onSubmit} className="grid gap-4 md:grid-cols-2">
          <Field label="Disaster">
            <EnumSelect value={form.emergencyType} values={emergencyType} onChange={(value) => setForm({ ...form, emergencyType: value, disasterEventId: "" })} />
          </Field>
          <IdSelect
            label="Registered disaster"
            required={false}
            value={form.disasterEventId}
            onChange={(id) => {
              if (id === unregisteredDisaster) {
                setForm({ ...form, disasterEventId: id });
                return;
              }
              const row = (disasters.data ?? []).find((item) => item.id === id);
              setForm({ ...form, disasterEventId: id, emergencyType: row?.disasterType ?? form.emergencyType, description: row?.description || form.description });
            }}
            options={[
              {
                id: unregisteredDisaster,
                label: "Not registered yet",
                fields: [
                  { label: "Status", value: "Not on file yet" },
                  { label: "Type", value: form.emergencyType },
                  { label: "Next", value: "This request registers the disaster for staff to confirm" },
                ],
              },
              ...(disasters.data ?? [])
                .filter((row) => row.status === "ACTIVE" || row.status === "CONTAINED")
                .map((row) => ({
                id: row.id,
                label: `${label(row.disasterType)} · ${row.description || label(row.status)}`,
                fields: [
                  { label: "Id", value: row.id },
                  { label: "Type", value: label(row.disasterType) },
                  { label: "Status", value: label(row.status) },
                  { label: "Description", value: row.description },
                ],
              })),
            ]}
          />
          <Field label="Assistance">
            <EnumSelect value={form.assistanceType} values={assistanceType} onChange={(value) => setForm({ ...form, assistanceType: value })} />
          </Field>
          <Field label="Condition">
            <EnumSelect value={form.condition} values={victimCondition} onChange={(value) => setForm({ ...form, condition: value })} />
          </Field>
          <Field label="People">
            <input className={inputClass} type="number" min={1} value={form.numberOfPeople} onChange={(event) => setForm({ ...form, numberOfPeople: event.target.value })} required />
          </Field>
          {staff && (
            <Field label="Location accuracy">
              <EnumSelect value={form.accuracy} values={locationAccuracy} onChange={(value) => setForm({ ...form, accuracy: value })} />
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
              <button type="button" className={buttonClass} disabled={locating} onClick={useDeviceGps}>
                {locating ? "Finding location…" : "Use device GPS"}
              </button>
              <span className="self-center text-xs text-slate-500">
                {locating
                  ? "Waiting for the browser location prompt. The map stays available."
                  : selected
                    ? `${selected.latitude.toFixed(5)}, ${selected.longitude.toFixed(5)} (${form.source || "not chosen"})`
                    : "No point selected. You can choose one on the map."}
              </span>
            </div>
            <LeafletMap markers={markers} selected={selected} onSelect={onSelect} className="h-[min(32rem,70vh)] min-h-80 rounded-2xl border border-slate-200 dark:border-slate-700" />
          </div>
          {disasters.error && <p className="text-sm text-red-600 md:col-span-2">{disasters.error}</p>}
          <button className={buttonClass} disabled={pending} type="submit">{pending ? "Saving…" : editingRequestId ? "Update request" : "Register request"}</button>
          {editingRequestId && <button type="button" className={quietButtonClass} onClick={() => setEditingRequestId("")}>New request</button>}
        </form>
      </Panel>
      )}

      {tab === "map" && admin && <RequestMap requests={requests.data ?? []} />}

      {tab === "queue" && (
      <Panel title={admin ? "Manage requests" : "Request queue"}>
        {staff && (
          <AsyncNotice
            loading={requests.loading}
            error={requests.error}
            empty={(requests.data ?? []).length === 0}
            emptyText="No victim requests are recorded."
          >
            <RecordList
              selectedId={selectedRequestId}
              onSelect={(id) => {
                const row = (requests.data ?? []).find((item) => item.id === id);
                if (!row) {
                  return;
                }
                setEditingRequestId(row.id);
                setForm((current) => ({
                  ...current,
                  emergencyType: row.emergencyType,
                  assistanceType: row.assistanceType,
                  condition: row.condition,
                  description: row.description,
                  numberOfPeople: String(row.numberOfPeople),
                  contactName: row.contactName ?? "",
                  contactNumber: row.contactNumber ?? "",
                  district: row.district ?? "",
                  province: row.province ?? "",
                  disasterEventId: row.disasterEventId,
                  accuracy: row.locationAccuracy ?? current.accuracy,
                }));
                if (row.latitude != null && row.longitude != null) {
                  setSelected({ latitude: row.latitude, longitude: row.longitude });
                }
                if (!admin) {
                  setTab("register");
                }
                setNotice(`${row.contactName || label(row.emergencyType)} loaded.`);
              }}
              rows={(requests.data ?? []).map((row) => {
                const next = nextRequestStatus[row.status] ?? [];
                return {
                  id: row.id,
                  title: `${row.contactName || label(row.emergencyType)} · ${label(row.status)}`,
                  detail: `${row.numberOfPeople} people · ${label(row.condition)}`,
                  columns: [
                    { label: "Name", value: row.contactName || "-" },
                    { label: "Phone", value: row.contactNumber || "-" },
                    { label: "Emergency", value: label(row.emergencyType) },
                    { label: "Assistance", value: label(row.assistanceType) },
                    { label: "Condition", value: label(row.condition) },
                    { label: "Priority", value: row.priorityLevel ? label(row.priorityLevel) : "Unscored" },
                    { label: "Status", value: label(row.status) },
                    { label: "People", value: String(row.numberOfPeople) },
                    { label: "District", value: row.district || "-" },
                    { label: "Province", value: row.province || "-" },
                    { label: "Description", value: row.description || "-" },
                    { label: "Id", value: row.id },
                  ],
                  actions: (
                    <TableActions>
                      {next.map((status) => (
                        <TableActionButton key={status} action={status} disabled={pending} onClick={() => updateStatus(row, status)} />
                      ))}
                      {next.length === 0 && <span className="text-xs text-slate-400">-</span>}
                    </TableActions>
                  ),
                };
              })}
            />
          </AsyncNotice>
        )}
      </Panel>
      )}
      {tab === "team" && staff && <RequestTeamAssign requests={requests.data ?? []} onChanged={requests.reload} />}
      {tab === "tools" && staff && <RequestTools />}
    </PageLayout>
  );
}

function openRequest(status: string): boolean {
  return status === "PENDING" || status === "ASSIGNED" || status === "IN_PROGRESS";
}

type DisasterPin = { id: string; disasterType: string; status: string; latitude: number; longitude: number };
type ZonePin = { id: string; zoneName: string; latitude: number; longitude: number; boundaryGeoJson?: string; effectiveRiskLevel?: string };
type ShelterPin = { id: string; latitude: number; longitude: number; status: string; availableBeds?: number };

function RequestMap({ requests }: { requests: RequestRow[] }) {
  const { enabled, visibleLayers, toggleLayer, role } = useMapLayers(requestMapLayers);
  const disasters = useQuery<DisasterPin[]>(layerIsEnabled(enabled, "disasters", role) ? `/api/v1/geo-map/disasters${sriLankaBoundsQuery}` : null);
  const zones = useQuery<ZonePin[]>(layerIsEnabled(enabled, "zones", role) ? `/api/v1/geo-map/zones${sriLankaBoundsQuery}` : null);
  const shelters = useQuery<ShelterPin[]>(layerIsEnabled(enabled, "shelters", role) ? `/api/v1/geo-map/shelters${sriLankaBoundsQuery}` : null);
  const markers = useMemo<MapMarker[]>(() => {
    const next: MapMarker[] = [];
    (disasters.data ?? []).forEach((item) => next.push({
      id: `disaster-${item.id}`,
      entityType: "disaster",
      entityId: item.id,
      latitude: item.latitude,
      longitude: item.longitude,
      color: mapLayerStyle.disasters.color,
      kind: "Disaster",
      label: `${item.disasterType} · ${item.status}`,
      title: `${item.disasterType} disaster`,
      detail: `Status ${item.status}. This pin is the disaster event.`,
    }));
    if (layerIsEnabled(enabled, "victims", role)) {
      requests.forEach((request) => {
        if (request.latitude == null || request.longitude == null || !openRequest(request.status)) {
          return;
        }
        next.push({
          id: `request-${request.id}`,
          entityType: "victim",
          entityId: request.id,
          latitude: request.latitude,
          longitude: request.longitude,
          district: request.district,
          province: request.province,
          color: mapLayerStyle.victims.color,
          kind: "Request",
          label: `${request.emergencyType} · ${request.status} · ${request.priorityLevel ?? "unscored"} · ${request.numberOfPeople} people`,
          title: `${request.emergencyType} request`,
          detail: `Open request, currently ${request.status}. Priority ${request.priorityLevel ?? "not set"}. ${request.numberOfPeople} people need help here.`,
        });
      });
    }
    (zones.data ?? []).forEach((zone) => next.push({
      id: `zone-${zone.id}`,
      entityType: "zone",
      entityId: zone.id,
      latitude: zone.latitude,
      longitude: zone.longitude,
      color: mapLayerStyle.zones.color,
      kind: "Zone",
      label: `${zone.zoneName} · risk ${zone.effectiveRiskLevel ?? "UNASSESSED"}`,
      title: zone.zoneName,
      detail: `Disaster zone. Current risk is ${zone.effectiveRiskLevel ?? "UNASSESSED"}.`,
      polygon: zone.boundaryGeoJson,
    }));
    (shelters.data ?? []).forEach((shelter) => next.push({
      id: `shelter-${shelter.id}`,
      entityType: "shelter",
      entityId: shelter.id,
      latitude: shelter.latitude,
      longitude: shelter.longitude,
      color: mapLayerStyle.shelters.color,
      kind: "Shelter",
      label: `Shelter ${shelter.status} · ${shelter.availableBeds ?? 0} beds free`,
      title: "Shelter",
      detail: `${shelter.status}. ${shelter.availableBeds ?? 0} beds are still free.`,
    }));
    return next.filter((marker) => Number.isFinite(marker.latitude) && Number.isFinite(marker.longitude));
  }, [requests, disasters.data, zones.data, shelters.data, enabled, role]);
  const error = disasters.error || zones.error || shelters.error;
  useAnnounce(error);
  const loading = disasters.loading || zones.loading || shelters.loading;
  const status = error
    ? error
    : loading
      ? "Loading map layers…"
      : markers.length === 0
        ? "No ongoing disasters or open requests match the selected layers."
        : "";

  return (
    <section className="relative h-[min(40rem,78vh)] min-h-[28rem] overflow-hidden rounded-2xl border border-slate-200 dark:border-slate-700">
      <h2 className="sr-only">Request map</h2>
      <LeafletMap
        markers={markers}
        className="h-full"
        legend={legendItems(visibleLayers, enabled)}
        onToggleLayer={toggleLayer}
        status={status}
      />
    </section>
  );
}
