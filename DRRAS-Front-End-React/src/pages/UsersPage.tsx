import { useState, type FormEvent } from "react";
import { AsyncNotice, buttonClass, dangerButtonClass, Feedback, Field, inputClass, Panel, quietButtonClass, RecordList } from "../components/ui/FormBits";
import { api } from "../lib/api";
import { PASSWORD_POLICY, passwordAccepted } from "../lib/passwordPolicy";
import { rowsOf } from "../lib/records";
import { useFeedback } from "../lib/useFeedback";
import { useQuery } from "../lib/useQuery";

type User = {
  id: string;
  username: string;
  email: string;
  phone: string;
  role: "ADMIN" | "OFFICER" | "PUBLIC";
  active?: boolean;
};

const roles = ["ADMIN", "OFFICER", "PUBLIC"] as const;

export default function UsersPage() {
  const users = useQuery<User[]>("/api/v1/users");
  const feedback = useFeedback();
  const [form, setForm] = useState({ username: "", email: "", password: "", phone: "", role: "OFFICER" });
  const rows = rowsOf(users.data);

  async function createUser(event: FormEvent) {
    event.preventDefault();
    if (!passwordAccepted(form.password)) {
      await feedback.run(async () => {
        throw new Error(PASSWORD_POLICY);
      });
      return;
    }
    await feedback.run(async () => {
      await api("/api/v1/users", {
        method: "POST",
        body: JSON.stringify({ ...form, active: true }),
      });
      users.reload();
      return "Account created. The password is not shown again.";
    });
  }

  async function updateUser(user: User, patch: Partial<Pick<User, "role" | "active">>) {
    await feedback.run(async () => {
      await api(`/api/v1/users/${user.id}`, {
        method: "PUT",
        body: JSON.stringify({
          username: user.username,
          email: user.email,
          phone: user.phone,
          role: patch.role ?? user.role,
          active: patch.active ?? user.active,
        }),
      });
      users.reload();
      return "Account updated.";
    });
  }

  async function remove(id: string) {
    if (!window.confirm("Delete this account? This cannot be undone.")) {
      return;
    }
    await feedback.run(async () => {
      await api(`/api/v1/users/${id}`, { method: "DELETE" });
      users.reload();
      return "Account deleted.";
    });
  }

  return (
    <div className="space-y-6">
      <Panel title="Accounts">
        <p className="text-sm text-slate-500">Only administrators can create officers, disable accounts, or delete users. Passwords are write-only.</p>
        <Feedback message={feedback.message} error={feedback.error} />
        <AsyncNotice loading={users.loading} error={users.error} empty={rows.length === 0} emptyText="No accounts are recorded." onRetry={users.reload}>
          <RecordList rows={rows.map((user) => ({
            id: user.id,
            title: `${user.username} · ${user.role} · ${user.active === false ? "disabled" : "active"}`,
            detail: `${user.email} · ${user.phone}`,
          }))} />
          <div className="space-y-3">
            {rows.map((user) => (
              <div key={user.id} className="flex flex-wrap items-center gap-2">
                <span className="min-w-24 text-sm font-medium text-slate-700 dark:text-slate-200">{user.username}</span>
                <div className="w-40">
                  <select className={inputClass} value={user.role} aria-label={`Role for ${user.username}`} onChange={(event) => updateUser(user, { role: event.target.value as User["role"] })}>
                    {roles.map((role) => <option key={role}>{role}</option>)}
                  </select>
                </div>
                <button type="button" className={quietButtonClass} onClick={() => updateUser(user, { active: user.active === false })}>
                  {user.active === false ? "Enable" : "Disable"}
                </button>
                <button type="button" className={dangerButtonClass} onClick={() => remove(user.id)}>Delete</button>
              </div>
            ))}
          </div>
        </AsyncNotice>
      </Panel>
      <Panel title="Create an account">
        <form onSubmit={createUser} className="grid gap-3 md:grid-cols-2">
          <Field label="Username"><input className={inputClass} value={form.username} required pattern="[A-Za-z0-9_]{3,50}" onChange={(event) => setForm({ ...form, username: event.target.value })} /></Field>
          <Field label="Email"><input className={inputClass} type="email" value={form.email} required onChange={(event) => setForm({ ...form, email: event.target.value })} /></Field>
          <Field label="Password"><input className={inputClass} type="password" value={form.password} required onChange={(event) => setForm({ ...form, password: event.target.value })} /></Field>
          <Field label="Phone"><input className={inputClass} value={form.phone} required placeholder="0771234567" onChange={(event) => setForm({ ...form, phone: event.target.value })} /></Field>
          <Field label="Role">
            <select className={inputClass} value={form.role} onChange={(event) => setForm({ ...form, role: event.target.value })}>
              {roles.map((role) => <option key={role}>{role}</option>)}
            </select>
          </Field>
          <p className="text-xs text-slate-500 md:col-span-2">{PASSWORD_POLICY} Phone numbers are 10 digits, with an optional leading +.</p>
          <button className={buttonClass} type="submit" disabled={feedback.pending}>Create account</button>
        </form>
      </Panel>
    </div>
  );
}
