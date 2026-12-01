
import { useAuth } from "../auth/AuthContext";

export default function Dashboard() {
  const { user, logout, loading, isAuthenticated } = useAuth();

  if (loading) {
    return <div className="p-8">Loading...</div>;
  }

  if (!user) return null;

  const dashboardTitles = {
    ADMIN: "Administrator Dashboard",
    DOCTOR: "Doctor Dashboard",
    RECEPTIONIST: "Receptionist Dashboard",
    PATIENT: "Patient Dashboard",
  };

  return (
    <div className="min-h-screen bg-slate-100">
      <header className="flex items-center justify-between bg-white px-8 py-4 shadow-sm">
        <h1 className="text-xl font-bold text-slate-900">
          Smart Hospital
        </h1>

        <button
          onClick={() => void logout()}
          className="rounded-md bg-red-600 px-4 py-2 text-white hover:bg-red-700"
        >
          Logout
        </button>
      </header>

      <main className="p-8">
        <h2 className="text-2xl font-bold">
          {dashboardTitles[user.role]}
        </h2>

        <div className="mt-6 rounded-xl bg-white p-6 shadow-sm">
          <p className="text-slate-600">
            Welcome, <strong>{user.username}</strong>
          </p>
          <p className="mt-2 text-sm text-slate-500">
            Role: {user.role}
          </p>
          <p className="mt-2 text-sm text-slate-500">
            Email: {user.email}
          </p>
        </div>
      </main>
    </div>
  );
}
