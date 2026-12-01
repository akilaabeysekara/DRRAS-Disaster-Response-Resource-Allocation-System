import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider } from "../context/AuthContext";
import DashboardLayout from "../layouts/DashboardLayout";
import Dashboard from "../pages/Dashboard";
import DecisionSupport from "../pages/DecisionSupport";
import Donations from "../pages/Donations";
import Login from "../pages/Login";
import MapPage from "../pages/MapPage";
import Operations from "../pages/Operations";
import Resources from "../pages/Resources";
import VictimRequest from "../pages/VictimRequest";

function AppRoutes() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route element={<DashboardLayout />}>
            <Route path="/" element={<Navigate to="/dashboard" replace />} />
            <Route path="/dashboard" element={<Dashboard />} />
            <Route path="/victim-requests" element={<VictimRequest />} />
            <Route path="/map" element={<MapPage />} />
            <Route path="/operations" element={<Operations />} />
            <Route path="/resources" element={<Resources />} />
            <Route path="/donations" element={<Donations />} />
            <Route path="/decision-support" element={<DecisionSupport />} />
            <Route path="/analytics" element={<Navigate to="/decision-support" replace />} />
          </Route>
          <Route path="/login" element={<Login />} />
          <Route path="*" element={<main className="p-8 text-slate-700">That page is not part of DRRAS.</main>} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default AppRoutes;
