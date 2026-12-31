import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { buttonClass, Panel } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { isAdmin, isStaff } from "../lib/roles";

export default function AccountPage() {
  const { session, logout } = useAuth();
  if (!session) {
    return (
      <PageLayout>
        <Panel title="Account">
          <p className="text-sm text-slate-500">Sign in to see the role stored for this browser session.</p>
          <Link className={buttonClass} to="/login">Sign in</Link>
        </Panel>
      </PageLayout>
    );
  }

  return (
    <PageLayout className="gap-6">
      <Panel title="This session">
        <dl className="grid gap-3 text-sm sm:grid-cols-2">
          <div><dt className="text-slate-500">Username</dt><dd className="font-medium">{session.username}</dd></div>
          <div><dt className="text-slate-500">Email</dt><dd className="font-medium">{session.email}</dd></div>
          <div><dt className="text-slate-500">Role</dt><dd className="font-medium">{session.role}</dd></div>
          <div>
            <dt className="text-slate-500">Access</dt>
            <dd className="font-medium">
              {isAdmin(session.role)
                ? "Administrator: accounts, deletions, and donation payments, plus officer operations."
                : isStaff(session.role)
                  ? "Officer: operational records. Deletion and payment recording stay with administrators."
                  : "Public: register requests and record donations. Operational queues stay hidden."}
            </dd>
          </div>
        </dl>
        <p className="text-sm text-slate-500">
          DRRAS has no self-service profile endpoint. An administrator updates username, phone, role, or active status from Accounts.
        </p>
        <button
          type="button"
          className={buttonClass}
          onClick={() => {
            if (!window.confirm("Are you sure you want to sign out?")) {
              return;
            }
            logout().catch(() => undefined);
          }}
        >
          Sign out
        </button>
      </Panel>
    </PageLayout>
  );
}
