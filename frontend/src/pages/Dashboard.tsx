import { Activity, ArrowRight, ClipboardList, HeartPulse, ShieldCheck, Users, CalendarClock } from "lucide-react";
import { Link } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import AppLayout from "../components/AppLayout";

export default function Dashboard() {
  const { user } = useAuth();
  const isClinical = user?.role === "DOCTOR" || user?.role === "ADMIN";
  const cards = [
    { title: "Patient records", description: "Open a patient profile using its hospital patient ID.", to: "/patients", icon: Users, roles: ["ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT"] },
    { title: "Readmission prediction", description: "Run the research ML model and review saved prediction history.", to: "/readmission", icon: Activity, roles: ["ADMIN", "DOCTOR"] },
  ].filter((card) => user && card.roles.includes(user.role));

  return (
    <AppLayout>
      <div className="overflow-hidden rounded-3xl bg-gradient-to-br from-slate-950 via-teal-950 to-teal-800 p-6 text-white sm:p-9">
        <div className="flex flex-col justify-between gap-8 md:flex-row md:items-end">
          <div className="max-w-2xl"><div className="inline-flex items-center gap-2 rounded-full border border-white/20 bg-white/10 px-3 py-1 text-xs text-teal-100"><HeartPulse size={14} /> Smart Hospital Management & EHR</div><h1 className="mt-5 text-3xl font-bold tracking-tight sm:text-4xl">Good to see you, {user?.username}.</h1><p className="mt-3 max-w-xl text-sm leading-6 text-teal-100/80">Your hospital workspace for patient records, clinical workflows and responsible data-driven insights.</p></div>
          <div className="rounded-2xl border border-white/15 bg-white/10 p-4 backdrop-blur"><p className="text-xs text-teal-100">Signed in role</p><p className="mt-1 text-xl font-semibold">{user?.role}</p><div className="mt-3 flex items-center gap-2 text-xs text-teal-100"><ShieldCheck size={14} /> Authenticated session</div></div>
        </div>
      </div>
      <div className="mt-8 flex items-center justify-between"><div><h2 className="text-xl font-bold tracking-tight">Your workspace</h2><p className="mt-1 text-sm text-slate-500">Choose a module to continue.</p></div><span className="rounded-full bg-teal-50 px-3 py-1 text-xs font-semibold text-teal-800">{user?.role}</span></div>
      <div className="mt-5 grid gap-4 md:grid-cols-2 xl:grid-cols-3">
        {cards.map(({ title, description, to, icon: Icon }) => <Link key={to} to={to} className="group rounded-2xl border border-slate-200 bg-white p-6 shadow-sm transition hover:-translate-y-0.5 hover:border-teal-300 hover:shadow-md"><div className="flex items-start justify-between"><div className="rounded-xl bg-teal-50 p-3 text-teal-700"><Icon size={22} /></div><ArrowRight className="text-slate-300 transition group-hover:translate-x-1 group-hover:text-teal-700" size={19} /></div><h3 className="mt-5 font-semibold">{title}</h3><p className="mt-2 text-sm leading-6 text-slate-500">{description}</p><span className="mt-5 inline-flex text-sm font-semibold text-teal-700">Open module <ArrowRight className="ml-2" size={16} /></span></Link>)}
        <div className="rounded-2xl border border-dashed border-slate-300 bg-slate-50 p-6"><div className="w-fit rounded-xl bg-white p-3 text-slate-500 shadow-sm"><CalendarClock size={22} /></div><h3 className="mt-5 font-semibold">More hospital modules</h3><p className="mt-2 text-sm leading-6 text-slate-500">Appointments, admissions, billing, laboratory and FHIR workflows will be connected in upcoming frontend steps.</p></div>
      </div>
      {isClinical && <div className="mt-8 rounded-2xl border border-amber-200 bg-amber-50 p-5"><div className="flex gap-3"><ClipboardList className="mt-0.5 text-amber-700" size={19} /><div><h3 className="text-sm font-semibold text-amber-900">Clinical AI safety notice</h3><p className="mt-1 text-sm leading-6 text-amber-800">Readmission predictions are research outputs from a historical US diabetes dataset. They are not diagnoses, are not validated for Indian hospital populations, and must not guide treatment decisions.</p></div></div></div>}
    </AppLayout>
  );
}
