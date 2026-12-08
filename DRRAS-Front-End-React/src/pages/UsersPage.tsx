import { useState, type FormEvent } from "react";
import { AsyncNotice, buttonClass, dangerButtonClass, Feedback, Field, inputClass, Panel, quietButtonClass, RecordList, SectionTabs } from "../components/ui/FormBits";
import { api } from "../lib/api";
import { PASSWORD_POLICY, passwordAccepted } from "../lib/passwordPolicy";
import { rowsOf } from "../lib/records";
import { useSectionTab } from "../lib/sectionTab";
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
const accountTabs = ["accounts", "create"] as const;

export default function UsersPage() {
  const [tab, setTab] = useSectionTab(accountTabs, "accounts");
  const users = useQuery<User[]>("/api/v1/users");
  const feedback = useFeedback();
  const [form, setForm] = useState({ username: "", email: "", password: "", phone: "", role: "OFFICER" });
  const [editingUserId, setEditingUserId] = useState("");
  const rows = rowsOf(users.data);

  async function createUser(event: FormEvent) {
    event.preventDefault();
    if (!editingUserId && !passwordAccepted(form.password)) {
      await feedback.run(async () => {
        throw new Error(PASSWORD_POLICY);
      });
      return;
    }
    await feedback.run(async () => {
      if (editingUserId) {
        await api(`/api/v1/users/${editingUserId}`, {
          method: "PUT",
          body: JSON.stringify({
            username: form.username,
            email: form.email,
            phone: form.phone,
            role: form.role,
            password: form.password || undefined,
          }),
        });
        users.reload();
        return "Account updated.";
      }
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
      <Feedback message={feedback.message} error={feedback.error} />
      <SectionTabs
        label="Account sections"
        value={tab}
        onChange={setTab}
        tabs={[
          { id: "accounts", label: "Accounts" },
          { id: "create", label: "Create" },
        ]}
      />
      {tab === "accounts" && (
      <Panel title="Accounts">
        <p className="text-sm text-slate-500">Only administrators can create officers, disable accounts, or delete users. Passwords are write-only.</p>
        <AsyncNotice loading={users.loading} error={users.error} empty={rows.length === 0} emptyText="No accounts are recorded." onRetry={users.reload}>
          <RecordList
            selectedId={editingUserId}
            onSelect={(id) => {
              const user = rows.find((item) => item.id === id);
              if (!user) {
                return;
              }
              setEditingUserId(user.id);
              setForm({ username: user.username, email: user.email, password: "", phone: user.phone, role: user.role });
              setTab("create");
            }}
            rows={rows.map((user) => ({
              id: user.id,
              title: user.username,
              detail: user.email,
              columns: [
                { label: "Name", value: user.username },
                { label: "Email", value: user.email },
                { label: "Phone", value: user.phone },
                { label: "Role", value: user.role },
                { label: "Status", value: user.active === false ? "disabled" : "active" },
              ],
            }))}
          />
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
      )}
      {tab === "create" && (
      <Panel title="Create an account">
        <form onSubmit={createUser} className="grid gap-3 md:grid-cols-2">
          <Field label="Username"><input className={inputClass} value={form.username} required pattern="[A-Za-z0-9_]{3,50}" onChange={(event) => setForm({ ...form, username: event.target.value })} /></Field>
          <Field label="Email"><input className={inputClass} type="email" value={form.email} required onChange={(event) => setForm({ ...form, email: event.target.value })} /></Field>
          <Field label="Password"><input className={inputClass} type="password" value={form.password} required={!editingUserId} onChange={(event) => setForm({ ...form, password: event.target.value })} /></Field>
          <Field label="Phone"><input className={inputClass} value={form.phone} required placeholder="0771234567" onChange={(event) => setForm({ ...form, phone: event.target.value })} /></Field>
          <Field label="Role">
            <select className={inputClass} value={form.role} onChange={(event) => setForm({ ...form, role: event.target.value })}>
              {roles.map((role) => <option key={role}>{role}</option>)}
            </select>
          </Field>
          <p className="text-xs text-slate-500 md:col-span-2">{PASSWORD_POLICY} Phone numbers are 10 digits, with an optional leading +.</p>
          <button className={buttonClass} type="submit" disabled={feedback.pending}>{editingUserId ? "Update account" : "Create account"}</button>
        </form>
      </Panel>
      )}
    </div>
  );
}
