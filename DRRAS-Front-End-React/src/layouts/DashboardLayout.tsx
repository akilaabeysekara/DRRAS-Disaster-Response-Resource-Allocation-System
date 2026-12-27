import { Link, Outlet, useLocation } from "react-router-dom";
import { AlertTriangle, Siren } from "lucide-react";
import ChatBot from "../components/chatbot/ChatBot";
import DisasterWarningBanner from "../components/dashboard/DisasterWarningBanner";
import { ErrorBoundary } from "../components/ui/ErrorBoundary";
import { useAuth } from "../context/AuthContext";
import { isAdmin } from "../lib/roles";

function DashboardLayout() {
  const pathname = useLocation().pathname;
  const onDashboard = pathname === "/dashboard";
  const onMap = pathname === "/map";
  const { session } = useAuth();
  const admin = isAdmin(session?.role);

  return (
    <div className="flex flex-1 flex-col bg-slate-100 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      {onDashboard && (
        <div className="sticky top-16 z-40 shrink-0 border-b border-red-200 bg-red-50 dark:border-red-900 dark:bg-red-950">
          <div className="mx-auto flex min-h-11 max-w-screen-2xl items-center gap-3 px-4 py-2 sm:px-6 lg:px-8">
            <AlertTriangle size={18} strokeWidth={2.2} className="shrink-0 text-red-600 dark:text-red-300" aria-hidden="true" />
            <ErrorBoundary fallback={<p className="min-w-0 flex-1 text-sm leading-5 text-red-800 dark:text-red-100">Active disaster warnings could not be loaded.</p>}>
              <DisasterWarningBanner />
            </ErrorBoundary>
            {!admin && (
              <Link
                to="/victim-requests"
                className="drras-request-help inline-flex w-fit shrink-0 items-center gap-1.5 rounded-lg bg-white px-2.5 py-1.5 text-sm font-bold whitespace-nowrap text-red-600 ring-1 ring-red-300 transition hover:bg-red-100 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-red-600 dark:bg-white dark:text-red-600 dark:ring-red-300 dark:hover:bg-red-100"
              >
                <Siren size={14} strokeWidth={2.2} className="shrink-0 text-red-600" aria-hidden="true" />
                Request Help
              </Link>
            )}
          </div>
        </div>
      )}

      <main className={onMap ? "flex w-full flex-1 flex-col p-0" : onDashboard ? "flex w-full flex-1 flex-col px-4 pt-[1mm] pb-6 sm:px-6 lg:px-8 lg:pb-8" : "flex w-full flex-1 flex-col px-4 py-6 sm:px-6 lg:px-8 lg:py-8"}>
        <div className={onMap ? "flex w-full flex-1 flex-col" : "mx-auto flex w-full max-w-screen-2xl flex-1 flex-col"}>
          <Outlet />
        </div>
      </main>

      <ChatBot />
    </div>
  );
}

export default DashboardLayout;
