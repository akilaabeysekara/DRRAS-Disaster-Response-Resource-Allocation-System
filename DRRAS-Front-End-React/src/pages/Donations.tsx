import { useEffect, useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import CardCheckout from "../components/donations/CardCheckout";
import DonationDesk from "../components/donations/DonationDesk";
import { AsyncNotice, buttonClass, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList, SectionTabs, successTextClass, TableActionButton, TableActions } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { useAuth } from "../context/AuthContext";
import { useAnnounce } from "../lib/alerts";
import { api } from "../lib/api";
import { confirmDelete } from "../lib/confirm";
import { isAdmin, isStaff } from "../lib/roles";
import { useSectionTab } from "../lib/sectionTab";
import { useQuery } from "../lib/useQuery";

type Donor = { id: string; name: string; email: string; phone: string };
type Donation = { id: string; type: string; status?: string; donorId: string };
type PackageChoice = { id: string; name: string; type: string };
type RequestChoice = { id: string; emergencyType: string; status: string; contactName?: string; numberOfPeople?: number };
type PersonChoice = { id: string; name?: string; phone?: string };
type Distribution = { id: string; status: string; packageCount: number; victimRequestId: string; aidPackageId: string };

const donationTabs = ["records", "donors", "distribution", "verify", "items", "payments"] as const;
const emptyDonorForm = { name: "", email: "", phone: "" };

export default function Donations() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const publicAccount = session?.role === "PUBLIC";
  const [tab, setTab] = useSectionTab(donationTabs, "records");
  const donations = useQuery<Donation[]>(staff ? "/api/v1/donations" : null);
  const donors = useQuery<Donor[]>(staff ? "/api/v1/donors" : null);
  const packages = useQuery<PackageChoice[]>(staff ? "/api/v1/aid-packages" : null);
  const helpRequests = useQuery<RequestChoice[]>(staff ? "/api/v1/victim-requests" : null);
  const distributions = useQuery<Distribution[]>(staff ? "/api/v1/aid-distributions" : null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [profile, setProfile] = useState<Donor | null>(null);
  const [profileLoading, setProfileLoading] = useState(publicAccount);
  useAnnounce(error, message);
  const [goodsDonorId, setGoodsDonorId] = useState("");
  const [editingDonorId, setEditingDonorId] = useState("");
  const [donorForm, setDonorForm] = useState(emptyDonorForm);
  const [aid, setAid] = useState({ aidPackageId: "", victimRequestId: "", packageCount: "1", householdId: "", personId: "" });
  const [requestPeople, setRequestPeople] = useState<PersonChoice[]>([]);

  useEffect(() => {
    if (!publicAccount) {
      setProfile(null);
      setProfileLoading(false);
      return;
    }
    let active = true;
    setProfileLoading(true);
    api<Donor>("/api/v1/donors/me")
      .then((result) => {
        if (active) {
          setProfile(result);
        }
      })
      .catch((reason: unknown) => {
        if (!active) {
          return;
        }
        setProfile(null);
        setError(reason instanceof Error ? reason.message : "Request failed");
      })
      .finally(() => {
        if (active) {
          setProfileLoading(false);
        }
      });
    return () => {
      active = false;
    };
  }, [publicAccount, session?.email]);

  useEffect(() => {
    if (!aid.victimRequestId) {
      setRequestPeople([]);
      return;
    }
    let active = true;
    api<PersonChoice[]>(`/api/v1/victim-requests/${aid.victimRequestId}/people`)
      .then((rows) => {
        if (active) {
          setRequestPeople(rows);
        }
      })
      .catch(() => {
        if (active) {
          setRequestPeople([]);
        }
      });
    return () => {
      active = false;
    };
  }, [aid.victimRequestId]);

  async function run(action: () => Promise<void>) {
    setError("");
    setMessage("");
    try {
      await action();
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Request failed");
    }
  }

  async function loadDonor(id: string) {
    await run(async () => {
      const donor = await api<Donor>(`/api/v1/donors/${id}`);
      setEditingDonorId(donor.id);
      setDonorForm({ name: donor.name, email: donor.email, phone: donor.phone });
      setMessage(`Donor ${donor.name} loaded.`);
    });
  }

  async function saveDonor(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      if (editingDonorId) {
        const updated = await api<Donor>(`/api/v1/donors/${editingDonorId}`, {
          method: "PUT",
          body: JSON.stringify(donorForm),
        });
        setDonorForm({ name: updated.name, email: updated.email, phone: updated.phone });
        donors.reload();
        setMessage(`Donor ${updated.name} is updated.`);
        return;
      }
      const created = await api<Donor>("/api/v1/donors", {
        method: "POST",
        body: JSON.stringify(donorForm),
      });
      setEditingDonorId("");
      setDonorForm(emptyDonorForm);
      donors.reload();
      setMessage(`Donor ${created.name} is registered.`);
    });
  }

  async function deleteDonor(id: string, name: string) {
    if (!confirmDelete(`donor ${name}`)) {
      return;
    }
    await run(async () => {
      await api(`/api/v1/donors/${id}`, { method: "DELETE" });
      if (editingDonorId === id) {
        setEditingDonorId("");
        setDonorForm(emptyDonorForm);
      }
      donors.reload();
      setMessage(`Donor ${name} is deleted.`);
    });
  }

  async function recordGoods(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const created = await api<Donation>("/api/v1/donations", {
        method: "POST",
        body: JSON.stringify({ type: "GOODS", donorId: goodsDonorId }),
      });
      setMessage(`Goods donation ${created.id} is recorded. Add the items before verification.`);
      setGoodsDonorId("");
      donations.reload();
    });
  }

  async function createAid(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const created = await api<Distribution>("/api/v1/aid-distributions", {
        method: "POST",
        body: JSON.stringify({
          aidPackageId: aid.aidPackageId,
          victimRequestId: aid.victimRequestId,
          packageCount: Number(aid.packageCount),
          householdId: aid.householdId || undefined,
          personId: aid.personId || undefined,
        }),
      });
      setMessage(`Distribution ${created.id} is ${created.status}. Dispatch, delivery, and confirmation are separate human steps.`);
      distributions.reload();
    });
  }

  async function act(id: string, action: "dispatch" | "deliver" | "confirm" | "cancel") {
    await run(async () => {
      const body = action === "confirm"
        ? JSON.stringify({ acknowledgement: "OFFICER_AUTHORIZED", reason: "Officer confirmed the handover" })
        : undefined;
      const updated = await api<Distribution>(`/api/v1/aid-distributions/${id}/${action}`, {
        method: "POST",
        body,
      });
      setMessage(`Distribution ${updated.id} is ${updated.status}.`);
      distributions.reload();
    });
  }

  return (
    <PageLayout>
      {!session && (
        <Panel title="Donations">
          <p className="text-sm leading-6 text-slate-600 dark:text-slate-300">
            Create an account and sign in. A public account can pay by card. Officers and administrators record goods. Donation records stay with those roles.
          </p>
          <div className="flex flex-wrap gap-2">
            <Link className={buttonClass} to="/login" state={{ mode: "register" }}>Create an account</Link>
            <Link className={quietButtonClass} to="/login">Sign in</Link>
          </div>
        </Panel>
      )}

      {publicAccount && (
        <Panel title="Donations">
          {error && <p className="text-sm text-red-600">{error}</p>}
          {message && <p className={successTextClass}>{message}</p>}
          {profileLoading && <p className="text-sm text-slate-500">Loading your donation account…</p>}
          {!profileLoading && profile && (
            <>
              <p className="text-sm leading-6 text-slate-600 dark:text-slate-300">
                This account donates as {profile.name} ({profile.email}). Pay by card on this page. It does not list donation records, and it does not accept goods. Officers record physical gifts when they receive them.
              </p>
              <CardCheckout profile={profile} />
            </>
          )}
        </Panel>
      )}

      {staff && (
        <>
        <SectionTabs
          label="Donation sections"
          value={tab}
          onChange={setTab}
          tabs={[
            { id: "records", label: "Records" },
            { id: "donors", label: "Donors" },
            { id: "distribution", label: "Distribution" },
            { id: "verify", label: "Verify" },
            { id: "items", label: "Items" },
            { id: "payments", label: "Payments" },
          ]}
        />
        {error && <p className="text-sm text-red-600">{error}</p>}
        {message && <p className={successTextClass}>{message}</p>}
        {tab === "records" && (
        <Panel title="Donation records">
          <form onSubmit={recordGoods} className="grid gap-3 md:grid-cols-[1fr_auto] md:items-end">
            <IdSelect
              label="Donor"
              value={goodsDonorId}
              onChange={setGoodsDonorId}
              options={(donors.data ?? []).map((row) => ({
                id: row.id,
                label: row.name,
                fields: [
                  { label: "Id", value: row.id },
                  { label: "Name", value: row.name },
                  { label: "Email", value: row.email },
                  { label: "Phone", value: row.phone },
                ],
              }))}
            />
            <button className={buttonClass} type="submit">Record goods donation</button>
          </form>
          <AsyncNotice loading={donations.loading} error={donations.error} empty={(donations.data ?? []).length === 0} emptyText="No donations are recorded.">
            <RecordList
              selectedId={goodsDonorId}
              onSelect={(id) => {
                const row = (donations.data ?? []).find((item) => item.id === id);
                if (row) {
                  setGoodsDonorId(row.donorId);
                }
              }}
              rows={(donations.data ?? []).map((row) => {
                const donor = (donors.data ?? []).find((item) => item.id === row.donorId);
                return {
                  id: row.id,
                  title: `${row.type} · ${row.status ?? "recorded"}`,
                  detail: donor?.name ?? row.donorId,
                  columns: [
                    { label: "Type", value: row.type },
                    { label: "Status", value: row.status ?? "recorded" },
                    { label: "Donor", value: donor?.name ?? row.donorId },
                    { label: "Email", value: donor?.email || "-" },
                    { label: "Phone", value: donor?.phone || "-" },
                    { label: "Id", value: row.id },
                  ],
                };
              })}
            />
          </AsyncNotice>
        </Panel>
        )}

        {tab === "donors" && (
        <Panel title="Registered donors">
          <form onSubmit={saveDonor} className="grid gap-3 md:grid-cols-2">
            <Field label="Name"><input className={inputClass} value={donorForm.name} required maxLength={100} onChange={(event) => setDonorForm({ ...donorForm, name: event.target.value })} /></Field>
            <Field label="Email"><input className={inputClass} type="email" value={donorForm.email} required onChange={(event) => setDonorForm({ ...donorForm, email: event.target.value })} /></Field>
            <Field label="Phone"><input className={inputClass} value={donorForm.phone} required pattern="\+?[0-9]{10}" placeholder="0771234567" onChange={(event) => setDonorForm({ ...donorForm, phone: event.target.value })} /></Field>
            {editingDonorId && <Field label="Id"><input className={inputClass} value={editingDonorId} readOnly /></Field>}
            <div className="flex flex-wrap items-end gap-2">
              <button className={buttonClass} type="submit">{editingDonorId ? "Update donor" : "Create donor"}</button>
              <button type="button" className={quietButtonClass} onClick={() => { setEditingDonorId(""); setDonorForm(emptyDonorForm); }}>Clear</button>
            </div>
          </form>
          <AsyncNotice loading={donors.loading} error={donors.error} empty={(donors.data ?? []).length === 0} emptyText="No donors are recorded.">
            <RecordList
              selectedId={editingDonorId}
              onSelect={loadDonor}
              rows={(donors.data ?? []).map((donor) => ({
                id: donor.id,
                title: donor.name,
                detail: donor.email,
                columns: [
                  { label: "Name", value: donor.name },
                  { label: "Email", value: donor.email },
                  { label: "Phone", value: donor.phone || "-" },
                  { label: "Id", value: donor.id },
                ],
                actions: isAdmin(session?.role) ? (
                  <TableActions>
                    <TableActionButton action="Delete" onClick={() => deleteDonor(donor.id, donor.name)} />
                  </TableActions>
                ) : undefined,
              }))}
            />
          </AsyncNotice>
        </Panel>
        )}

        {tab === "distribution" && (
        <Panel title="Aid distribution">
          <form onSubmit={createAid} className="grid gap-3 md:grid-cols-3">
            <IdSelect label="Aid package" value={aid.aidPackageId} onChange={(id) => setAid({ ...aid, aidPackageId: id })} options={(packages.data ?? []).map((row) => ({ id: row.id, label: row.name, fields: [{ label: "Id", value: row.id }, { label: "Name", value: row.name }, { label: "Type", value: row.type }] }))} />
            <IdSelect label="Victim request" value={aid.victimRequestId} onChange={(id) => { const row = (helpRequests.data ?? []).find((item) => item.id === id); setAid({ ...aid, victimRequestId: id, personId: "", packageCount: row?.numberOfPeople ? String(row.numberOfPeople) : aid.packageCount }); }} options={(helpRequests.data ?? []).map((row) => ({ id: row.id, label: `${row.contactName || row.emergencyType} · ${row.status}`, fields: [{ label: "Id", value: row.id }, { label: "Name", value: row.contactName ?? "" }, { label: "Type", value: row.emergencyType }, { label: "People", value: row.numberOfPeople != null ? String(row.numberOfPeople) : "" }] }))} />
            <Field label="Packages"><input className={inputClass} type="number" min={1} value={aid.packageCount} onChange={(event) => setAid({ ...aid, packageCount: event.target.value })} required /></Field>
            <Field label="Household id"><input className={inputClass} value={aid.householdId} onChange={(event) => setAid({ ...aid, householdId: event.target.value })} /></Field>
            <IdSelect label="Person" value={aid.personId} required={false} onChange={(id) => setAid({ ...aid, personId: id })} options={requestPeople.map((row) => ({ id: row.id, label: row.name || row.id, fields: [{ label: "Id", value: row.id }, { label: "Name", value: row.name ?? "" }, { label: "Phone", value: row.phone ?? "" }] }))} />
            <button className={`${buttonClass} self-end`} type="submit">Create distribution</button>
          </form>
          <AsyncNotice loading={distributions.loading} error={distributions.error} empty={(distributions.data ?? []).length === 0} emptyText="No aid distributions are recorded.">
            <RecordList
              onSelect={(id) => {
                const row = (distributions.data ?? []).find((item) => item.id === id);
                if (row) {
                  setAid({
                    aidPackageId: row.aidPackageId,
                    victimRequestId: row.victimRequestId,
                    packageCount: String(row.packageCount),
                    householdId: "",
                    personId: "",
                  });
                }
              }}
              rows={(distributions.data ?? []).map((row) => ({
                id: row.id,
                title: row.status,
                detail: `${row.packageCount} packages`,
                columns: [
                  { label: "Status", value: row.status },
                  { label: "Packages", value: String(row.packageCount) },
                  { label: "Request", value: row.victimRequestId },
                  { label: "Package", value: row.aidPackageId },
                  { label: "Id", value: row.id },
                ],
                actions: (
                  <TableActions>
                    <TableActionButton action="Dispatch" onClick={() => act(row.id, "dispatch")} />
                    <TableActionButton action="Deliver" onClick={() => act(row.id, "deliver")} />
                    <TableActionButton action="Confirm" onClick={() => act(row.id, "confirm")} />
                    <TableActionButton action="Cancel" onClick={() => act(row.id, "cancel")} />
                  </TableActions>
                ),
              }))}
            />
          </AsyncNotice>
        </Panel>
        )}

        <div className={tab === "verify" || tab === "items" || tab === "payments" ? undefined : "hidden"}>
          <DonationDesk
            donations={donations.data ?? []}
            donors={donors.data ?? []}
            admin={isAdmin(session?.role)}
            onChanged={donations.reload}
            section={tab === "items" || tab === "payments" ? tab : "verify"}
          />
        </div>
        </>
      )}
    </PageLayout>
  );
}
