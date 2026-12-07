import { Outlet } from "react-router-dom";
import { AlertTriangle } from "lucide-react";
import ChatBot from "../components/chatbot/ChatBot";

function DashboardLayout() {
  return (
    <div className="flex flex-1 flex-col bg-slate-100 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      <div className="border-b border-red-800 bg-red-700 dark:border-red-900 dark:bg-red-950">
        <div className="mx-auto flex min-h-11 max-w-screen-2xl items-center gap-3 px-4 py-2.5 sm:px-6 lg:px-8">
          <AlertTriangle size={18} strokeWidth={2.2} className="shrink-0 text-amber-200" />
          <p className="text-sm leading-5 text-red-50">
            <span className="font-semibold text-white">Active disaster warnings.</span>{" "}
            Monitor official disaster updates and emergency notifications.
          </p>
        </div>
      </div>

      <main className="flex w-full flex-1 flex-col px-4 py-6 sm:px-6 lg:px-8 lg:py-8">
        <div className="mx-auto flex w-full max-w-screen-2xl flex-1 flex-col">
          <Outlet />
        </div>
      </main>

      <ChatBot />
    </div>
  );
}

export default DashboardLayout;
