import { NavLink, useNavigate } from "react-router-dom";
import {
  Activity,
  Bed,
  ClipboardList,
  HeartPulse,
  LayoutDashboard,
  LogOut,
  Menu,
  Stethoscope,
  UserRound,
  Users,
  X,
} from "lucide-react";
import { useState } from "react";
import { useAuth } from "../auth/AuthContext";

const navigation = [
  { to: "/dashboard", label: "Overview", icon: LayoutDashboard, roles: ["ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT"] },
  { to: "/patients", label: "Patient records", icon: Users, roles: ["ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT"] },
  { to: "/readmission", label: "Risk prediction", icon: Activity, roles: ["ADMIN", "DOCTOR"] },
];

export default function AppLayout({ children }: { children: React.ReactNode }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [mobileOpen, setMobileOpen] = useState(false);

  async function handleLogout() {
    await logout();
    navigate("/login", { replace: true });
  }

  const links = navigation.filter((item) => user && item.roles.includes(user.role));

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900">
      {mobileOpen && (
        <button aria-label="Close navigation" className="fixed inset-0 z-40 bg-slate-950/40 lg:hidden" onClick={() => setMobileOpen(false)} />
      )}
      <aside className={`fixed inset-y-0 left-0 z-50 flex w-64 flex-col border-r border-slate-200 bg-white transition-transform lg:translate-x-0 ${mobileOpen ? "translate-x-0" : "-translate-x-full"}`}>
        <div className="flex h-20 items-center gap-3 border-b border-slate-100 px-6">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-teal-700 text-white"><HeartPulse size={22} /></div>
          <div><p className="font-bold tracking-tight">CareBridge</p><p className="text-xs text-slate-500">Hospital EHR</p></div>
          <button className="ml-auto rounded-lg p-2 text-slate-500 lg:hidden" onClick={() => setMobileOpen(false)} aria-label="Close menu"><X size={18} /></button>
        </div>
        <div className="px-4 py-6">
          <p className="px-3 pb-3 text-[11px] font-semibold uppercase tracking-[0.16em] text-slate-400">Workspace</p>
          <nav className="space-y-1">
            {links.map(({ to, label, icon: Icon }) => (
              <NavLink key={to} to={to} onClick={() => setMobileOpen(false)} className={({ isActive }) => `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition ${isActive ? "bg-teal-50 text-teal-800" : "text-slate-600 hover:bg-slate-50 hover:text-slate-900"}`}>
                <Icon size={18} strokeWidth={1.8} />{label}
              </NavLink>
            ))}
          </nav>
        </div>
        <div className="mt-auto border-t border-slate-100 p-4">
          <div className="mb-3 flex items-center gap-3 rounded-xl bg-slate-50 p-3">
            <div className="flex h-9 w-9 items-center justify-center rounded-full bg-teal-100 text-sm font-bold text-teal-800">{user?.username?.slice(0, 1).toUpperCase()}</div>
            <div className="min-w-0"><p className="truncate text-sm font-semibold">{user?.username}</p><p className="text-xs text-slate-500">{user?.role}</p></div>
          </div>
          <button onClick={() => void handleLogout()} className="flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium text-slate-600 hover:bg-rose-50 hover:text-rose-700"><LogOut size={18} />Sign out</button>
        </div>
      </aside>

      <div className="min-h-screen lg:pl-64">
        <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-slate-200 bg-white/90 px-4 backdrop-blur sm:px-8">
          <div className="flex items-center gap-3">
            <button className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden" onClick={() => setMobileOpen(true)} aria-label="Open menu"><Menu size={20} /></button>
            <div className="hidden items-center gap-2 text-sm text-slate-500 sm:flex"><Stethoscope size={16} /> Hospital workspace <span className="text-slate-300">/</span> <span className="font-medium text-slate-800">{user?.role?.toLowerCase()}</span></div>
            <span className="text-sm font-semibold sm:hidden">CareBridge</span>
          </div>
          <div className="flex items-center gap-2 text-sm text-slate-500"><span className="hidden sm:inline">Signed in as</span><UserRound size={16} /><span className="font-medium text-slate-800">{user?.username}</span></div>
        </header>
        <main className="mx-auto w-full max-w-7xl p-4 sm:p-8">{children}</main>
        <footer className="px-8 pb-6 text-center text-xs text-slate-400">CareBridge Hospital EHR · Authorized access only</footer>
      </div>
    </div>
  );
}
