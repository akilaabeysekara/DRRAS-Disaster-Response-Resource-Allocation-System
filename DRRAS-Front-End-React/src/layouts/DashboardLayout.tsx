
import { Outlet } from "react-router-dom";
import Navbar from "../components/layout_set/Navbar";
import Footer from "../components/layout_set/Footer";

import {
  AlertTriangle,
} from "lucide-react";
import ChatBot from "../components/chatbot/ChatBot";

function DashboardLayout() {
  return (
    <div
      className="
        min-h-screen

        bg-slate-100
        text-slate-900

        dark:bg-slate-950
        dark:text-white
      "
    >

      {/* Fixed Navbar */}
      <Navbar />


      {/* Fixed Emergency Warning Banner */}
      <div
        className="
          fixed
          top-20
          left-0
          right-0
          z-40

          border-b
          border-red-800

          bg-red-700

          px-6
          py-3

          dark:border-red-900
          dark:bg-red-950
        "
      >

        <div
          className="
            mx-auto
            flex
            max-w-screen-2xl
            items-center
            gap-3
          "
        >

          {/* Warning Icon */}
          <AlertTriangle
            size={20}
            strokeWidth={2.2}
            className="shrink-0 text-yellow-300"
          />

          {/* Warning Message */}
          <p className="text-sm text-red-100">

            <span className="font-semibold text-white">
              Active Disaster Warnings:
            </span>{" "}

            Monitor official disaster updates and emergency notifications.

          </p>

        </div>

      </div>


      {/* Main Content */}
      <main
        className="
          min-h-screen

          bg-slate-100

          px-4
          pb-32
          pt-[136px]

          sm:px-6
          lg:px-8

          dark:bg-slate-950
        "
      >

        <div className="mx-auto max-w-screen-2xl">

          <Outlet />

        </div>

      </main>


      {/* Fixed Footer */}
      <Footer />


      {/* DRRAS CHATBOT */}

      <ChatBot />

    </div>
  );
}

export default DashboardLayout;