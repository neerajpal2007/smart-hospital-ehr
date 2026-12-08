import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { AuthProvider } from "./auth/AuthContext";
import { ProtectedRoute, RoleBasedRoute, DashboardRedirect } from "./auth/ProtectedRoute";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";
import Patients from "./pages/Patients";
import Readmission from "./pages/Readmission";

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/" element={<DashboardRedirect />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route element={<ProtectedRoute />}>
            <Route path="/dashboard" element={<DashboardRedirect />} />
            <Route element={<RoleBasedRoute allowedRoles={["ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT"]} />}>
              <Route path="/patients" element={<Patients />} />
            </Route>
            <Route element={<RoleBasedRoute allowedRoles={["ADMIN", "DOCTOR"]} />}>
              <Route path="/readmission" element={<Readmission />} />
            </Route>
            <Route element={<RoleBasedRoute allowedRoles={["ADMIN"]} />}>
              <Route path="/admin/dashboard" element={<Dashboard />} />
            </Route>
            <Route element={<RoleBasedRoute allowedRoles={["DOCTOR", "ADMIN"]} />}>
              <Route path="/doctor/dashboard" element={<Dashboard />} />
            </Route>
            <Route element={<RoleBasedRoute allowedRoles={["RECEPTIONIST", "ADMIN"]} />}>
              <Route path="/receptionist/dashboard" element={<Dashboard />} />
            </Route>
            <Route element={<RoleBasedRoute allowedRoles={["PATIENT", "ADMIN"]} />}>
              <Route path="/patient/dashboard" element={<Dashboard />} />
            </Route>
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
