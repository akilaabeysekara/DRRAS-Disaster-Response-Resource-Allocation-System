import type { ReactNode } from "react";
import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import { PageLayout } from "../../layouts/PageLayout";
import { canSee, type NavAccess } from "../../lib/roles";

export function AccessDenied({ detail }: { detail?: string }) {
  return (
    <PageLayout>
      <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
        <h1 className="text-xl font-semibold text-slate-900 dark:text-white">Access denied</h1>
        <p className="mt-2 text-sm text-slate-600 dark:text-slate-300">
          {detail ?? "This account cannot open that part of DRRAS. The server still checks every request."}
        </p>
      </section>
    </PageLayout>
  );
}

export function RequireAccess({ access, children }: { access: NavAccess; children: ReactNode }) {
  const { session } = useAuth();
  const location = useLocation();
  if (!canSee(access, session?.role)) {
    if (!session && access !== "anyone") {
      return <Navigate to="/login" replace state={{ from: location.pathname, reason: "Sign in to continue." }} />;
    }
    return <AccessDenied />;
  }
  return children;
}
