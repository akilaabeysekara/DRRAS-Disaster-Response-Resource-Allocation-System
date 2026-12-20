import { useEffect, useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import CardCheckout from "../components/donations/CardCheckout";
import DonationDesk from "../components/donations/DonationDesk";
import { ActionRow, AsyncNotice, buttonClass, dangerButtonClass, Field, IdSelect, inputClass, Panel, quietButtonClass, RecordList, SectionTabs } from "../components/ui/FormBits";
import { useAuth } from "../context/AuthContext";
import { useAnnounce } from "../lib/alerts";
import { api } from "../lib/api";
import { isAdmin, isStaff } from "../lib/roles";
import { useSectionTab } from "../lib/sectionTab";
import { useQuery } from "../lib/useQuery";

type Donor = { id: string; name: string; email: string; phone: string };
type Donation = { id: string; type: string; status?: string; donorId: string };
type PackageChoice = { id: string; name: string; type: string };
type RequestChoice = { id: string; emergencyType: string; status: string; contactName?: string; numberOfPeople?: number };
type PersonChoice = { id: string; name?: string; phone?: string };
type Distribution = { id: string; status: string; packageCount: number; victimRequestId: string; aidPackageId: string };

const donationTabs = ["records", "distribution", "verify", "items", "payments"] as const;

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
    <div className="space-y-6">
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
          {message && <p className="text-sm text-emerald-700">{message}</p>}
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
        {error && <p className="text-sm text-red-600">{error}</p>}
        {message && <p className="text-sm text-emerald-700">{message}</p>}
        <SectionTabs
          label="Donation sections"
          value={tab}
          onChange={setTab}
          tabs={[
            { id: "records", label: "Records" },
            { id: "distribution", label: "Distribution" },
            { id: "verify", label: "Verify" },
            { id: "items", label: "Items" },
            { id: "payments", label: "Payments" },
          ]}
        />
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
                    { label: "Id", value: row.id },
                  ],
                };
              })}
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
                  { label: "Id", value: row.id },
                ],
              }))}
            />
            <div className="space-y-2">
              {(distributions.data ?? []).map((row) => (
                <ActionRow key={row.id} label={`${row.status} · ${row.packageCount} packages`} detail={row.id}>
                  <button type="button" className={buttonClass} onClick={() => act(row.id, "dispatch")}>Dispatch</button>
                  <button type="button" className={buttonClass} onClick={() => act(row.id, "deliver")}>Deliver</button>
                  <button type="button" className={buttonClass} onClick={() => act(row.id, "confirm")}>Confirm handover</button>
                  <button type="button" className={dangerButtonClass} onClick={() => act(row.id, "cancel")}>Cancel</button>
                </ActionRow>
              ))}
            </div>
          </AsyncNotice>
        </Panel>
        )}

        <div className={tab === "verify" || tab === "items" || tab === "payments" ? undefined : "hidden"}>
          <DonationDesk
            donations={donations.data ?? []}
            admin={isAdmin(session?.role)}
            onChanged={donations.reload}
            section={tab === "items" || tab === "payments" ? tab : "verify"}
          />
        </div>
        </>
      )}
    </div>
  );
}
