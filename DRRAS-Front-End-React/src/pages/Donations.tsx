import { useState, type FormEvent } from "react";
import DonationDesk from "../components/donations/DonationDesk";
import { AsyncNotice, buttonClass, dangerButtonClass, Field, inputClass, Panel, RecordList } from "../components/ui/FormBits";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";
import { isAdmin, isStaff } from "../lib/roles";
import { useQuery } from "../lib/useQuery";

type Donor = { id: string; name: string; email: string; phone: string };
type Donation = { id: string; type: string; status?: string; donorId: string };
type Distribution = { id: string; status: string; packageCount: number; victimRequestId: string; aidPackageId: string };

export default function Donations() {
  const { session } = useAuth();
  const signedIn = Boolean(session);
  const staff = isStaff(session?.role);
  const donations = useQuery<Donation[]>("/api/v1/donations");
  const distributions = useQuery<Distribution[]>(staff ? "/api/v1/aid-distributions" : null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [donor, setDonor] = useState({ name: "", email: "", phone: "" });
  const [donationType, setDonationType] = useState("GOODS");
  const [donorId, setDonorId] = useState("");
  const [aid, setAid] = useState({ aidPackageId: "", victimRequestId: "", packageCount: "1", householdId: "", personId: "" });

  async function run(action: () => Promise<void>) {
    setError("");
    setMessage("");
    try {
      await action();
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Request failed");
    }
  }

  async function createDonor(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const created = await api<Donor>("/api/v1/donors", { method: "POST", body: JSON.stringify(donor) });
      setDonorId(created.id);
      setMessage(`Donor ${created.id} recorded. Create the donation next.`);
    });
  }

  async function createDonation(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const created = await api<Donation>("/api/v1/donations", {
        method: "POST",
        body: JSON.stringify({ type: donationType, donorId }),
      });
      setMessage(`Donation ${created.id} is ${created.status ?? "recorded"}.`);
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
      <Panel title="Donations">
        {error && <p className="text-sm text-red-600">{error}</p>}
        {message && <p className="text-sm text-emerald-700">{message}</p>}
        <AsyncNotice loading={donations.loading} error={donations.error} empty={(donations.data ?? []).length === 0} emptyText="No donations are recorded.">
          <RecordList rows={(donations.data ?? []).map((row) => ({
            id: row.id,
            title: `${row.type} · ${row.status ?? "recorded"}`,
            detail: `Donor ${row.donorId} · ${row.id}`,
          }))} />
        </AsyncNotice>
        {signedIn && (
          <>
            <form onSubmit={createDonor} className="grid gap-3 md:grid-cols-4">
              <Field label="Donor name"><input className={inputClass} value={donor.name} onChange={(event) => setDonor({ ...donor, name: event.target.value })} required /></Field>
              <Field label="Email"><input className={inputClass} type="email" value={donor.email} onChange={(event) => setDonor({ ...donor, email: event.target.value })} required /></Field>
              <Field label="Phone"><input className={inputClass} value={donor.phone} onChange={(event) => setDonor({ ...donor, phone: event.target.value })} required /></Field>
              <button className={`${buttonClass} self-end`} type="submit">Record donor</button>
            </form>
            <form onSubmit={createDonation} className="grid gap-3 md:grid-cols-3">
              <Field label="Donor id"><input className={inputClass} value={donorId} onChange={(event) => setDonorId(event.target.value)} required /></Field>
              <Field label="Type">
                <select className={inputClass} value={donationType} onChange={(event) => setDonationType(event.target.value)}>
                  <option>GOODS</option>
                  <option>MONEY</option>
                </select>
              </Field>
              <button className={`${buttonClass} self-end`} type="submit">Record donation</button>
            </form>
          </>
        )}
        {!signedIn && <p className="text-sm text-slate-500">Sign in to record a donor and a donation. Reading the list does not require an account.</p>}
      </Panel>
      <Panel title="Aid distribution">
        {!staff && <p className="text-sm text-slate-500">Dispatch, delivery, and confirmation are officer actions. A QR code is not a credential.</p>}
        {staff && (
          <>
            <form onSubmit={createAid} className="grid gap-3 md:grid-cols-3">
              <Field label="Aid package id"><input className={inputClass} value={aid.aidPackageId} onChange={(event) => setAid({ ...aid, aidPackageId: event.target.value })} required /></Field>
              <Field label="Victim request id"><input className={inputClass} value={aid.victimRequestId} onChange={(event) => setAid({ ...aid, victimRequestId: event.target.value })} required /></Field>
              <Field label="Packages"><input className={inputClass} type="number" min={1} value={aid.packageCount} onChange={(event) => setAid({ ...aid, packageCount: event.target.value })} required /></Field>
              <Field label="Household id"><input className={inputClass} value={aid.householdId} onChange={(event) => setAid({ ...aid, householdId: event.target.value })} /></Field>
              <Field label="Person id"><input className={inputClass} value={aid.personId} onChange={(event) => setAid({ ...aid, personId: event.target.value })} /></Field>
              <button className={`${buttonClass} self-end`} type="submit">Create distribution</button>
            </form>
            <AsyncNotice loading={distributions.loading} error={distributions.error} empty={(distributions.data ?? []).length === 0} emptyText="No aid distributions are recorded.">
              {(distributions.data ?? []).map((row) => (
                <div key={row.id} className="flex flex-wrap items-center gap-2 border-b border-slate-200 py-2 dark:border-slate-800">
                  <span className="text-sm text-slate-700 dark:text-slate-200">{row.status} · {row.packageCount} packages · {row.id}</span>
                  <button type="button" className={buttonClass} onClick={() => act(row.id, "dispatch")}>Dispatch</button>
                  <button type="button" className={buttonClass} onClick={() => act(row.id, "deliver")}>Deliver</button>
                  <button type="button" className={buttonClass} onClick={() => act(row.id, "confirm")}>Confirm handover</button>
                  <button type="button" className={dangerButtonClass} onClick={() => act(row.id, "cancel")}>Cancel</button>
                </div>
              ))}
            </AsyncNotice>
          </>
        )}
      </Panel>
      {staff && (
        <DonationDesk
          donations={donations.data ?? []}
          admin={isAdmin(session?.role)}
          onChanged={donations.reload}
        />
      )}
    </div>
  );
}
