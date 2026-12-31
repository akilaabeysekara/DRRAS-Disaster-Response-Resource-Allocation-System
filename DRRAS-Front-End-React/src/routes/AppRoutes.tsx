import { BrowserRouter, Navigate, Outlet, Route, Routes } from "react-router-dom";
import { RequireAccess } from "../components/auth/RequireAccess";
import Footer from "../components/layout_set/Footer";
import Navbar from "../components/layout_set/Navbar";
import ScrollToTop from "../components/layout_set/ScrollToTop";
import AlertHost from "../components/ui/AlertHost";
import { ErrorBoundary } from "../components/ui/ErrorBoundary";
import { AuthProvider } from "../context/AuthContext";
import DashboardLayout from "../layouts/DashboardLayout";
import AccountPage from "../pages/AccountPage";
import AidPage from "../pages/AidPage";
import AlertsPage from "../pages/AlertsPage";
import DamagePage from "../pages/DamagePage";
import Dashboard from "../pages/Dashboard";
import DecisionSupport from "../pages/DecisionSupport";
import DonationPaymentResult from "../pages/DonationPaymentResult";
import Donations from "../pages/Donations";
import Login from "../pages/Login";
import ForgotPassword from "../pages/ForgotPassword";
import ResetPassword from "../pages/ResetPassword";
import MapPage from "../pages/MapPage";
import Operations from "../pages/Operations";
import ReportsPage from "../pages/ReportsPage";
import Resources from "../pages/Resources";
import UsersPage from "../pages/UsersPage";
import VictimRequest from "../pages/VictimRequest";
import WeatherPage from "../pages/WeatherPage";
import { AboutPage, ContactPage, FaqPage, HelpPage, ObjectivesPage, PrivacyPage, ReportIssuePage, TermsPage } from "../pages/site/SitePages";

function AppShell() {
  return (
    <div className="flex min-h-dvh w-full flex-1 flex-col bg-slate-100 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      <Navbar />
      <AlertHost />
      <div className="flex w-full min-w-0 flex-1 flex-col">
        <ErrorBoundary fallback={<main className="flex min-h-[calc(100dvh-4rem)] flex-1 items-center px-3 py-16"><div className="mx-auto w-full max-w-xl rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900"><h1 className="text-2xl font-semibold text-slate-900 dark:text-white">This page could not be displayed</h1><p className="mt-2 text-sm leading-6 text-slate-600 dark:text-slate-300">Reload the page. If the problem continues, the DRRAS API may be unavailable.</p></div></main>}>
          <Outlet />
        </ErrorBoundary>
      </div>
      <Footer />
    </div>
  );
}

function AppRoutes() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ScrollToTop />
        <Routes>
          <Route element={<AppShell />}>
          <Route element={<DashboardLayout />}>
            <Route path="/" element={<Navigate to="/dashboard" replace />} />
            <Route path="/dashboard" element={<Dashboard />} />
            <Route path="/account" element={<AccountPage />} />
            <Route path="/victim-requests" element={<VictimRequest />} />
            <Route path="/operations" element={<Operations />} />
            <Route path="/alerts" element={<AlertsPage />} />
            <Route path="/weather" element={<WeatherPage />} />
            <Route path="/damage" element={<RequireAccess access="staff"><DamagePage /></RequireAccess>} />
            <Route path="/donations" element={<Donations />} />
            <Route path="/donations/payment/return" element={<DonationPaymentResult />} />
            <Route path="/donations/payment/cancel" element={<DonationPaymentResult />} />
            <Route path="/map" element={<MapPage />} />
            <Route path="/resources" element={<RequireAccess access="staff"><Resources /></RequireAccess>} />
            <Route path="/aid" element={<RequireAccess access="staff"><AidPage /></RequireAccess>} />
            <Route path="/decision-support" element={<RequireAccess access="staff"><DecisionSupport /></RequireAccess>} />
            <Route path="/reports" element={<RequireAccess access="staff"><ReportsPage /></RequireAccess>} />
            <Route path="/users" element={<RequireAccess access="admin"><UsersPage /></RequireAccess>} />
            <Route path="/analytics" element={<Navigate to="/decision-support" replace />} />
            <Route path="/about" element={<AboutPage />} />
            <Route path="/objectives" element={<ObjectivesPage />} />
            <Route path="/privacy" element={<PrivacyPage />} />
            <Route path="/terms" element={<TermsPage />} />
            <Route path="/help" element={<HelpPage />} />
            <Route path="/contact" element={<ContactPage />} />
            <Route path="/faqs" element={<FaqPage />} />
            <Route path="/report-issue" element={<ReportIssuePage />} />
          </Route>
          <Route path="/login" element={<Login />} />
          <Route path="/forgot-password" element={<ForgotPassword />} />
          <Route path="/reset-password" element={<ResetPassword />} />
          <Route path="*" element={<main className="flex flex-1 items-center px-4 py-16 sm:px-6"><div className="mx-auto w-full max-w-xl rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900"><h1 className="text-2xl font-semibold text-slate-900 dark:text-white">Page not found</h1><p className="mt-2 text-sm leading-6 text-slate-600 dark:text-slate-300">That page is not part of DRRAS.</p></div></main>} />
          </Route>
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default AppRoutes;
