import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { HeartPulse, Mail, LockKeyhole, UserRound } from "lucide-react";
import { useAuth } from "../auth/AuthContext";

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ username: "", email: "", password: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  function updateField(field: keyof typeof form, value: string) {
    setForm((previous) => ({ ...previous, [field]: value }));
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      await register(form);
      navigate("/patients", { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Registration failed");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-950 px-4 py-10">
      <div className="grid w-full max-w-5xl overflow-hidden rounded-3xl bg-white shadow-2xl lg:grid-cols-2">
        <div className="hidden flex-col justify-between bg-gradient-to-br from-teal-900 to-slate-950 p-10 text-white lg:flex"><div className="flex items-center gap-3"><div className="rounded-xl bg-white/10 p-3"><HeartPulse size={25} /></div><div><p className="text-lg font-bold">CareBridge</p><p className="text-xs text-teal-100/70">Smart Hospital EHR</p></div></div><div><p className="text-sm font-semibold uppercase tracking-[0.2em] text-teal-200">Patient access</p><h1 className="mt-4 text-4xl font-bold leading-tight">Start with a secure patient account.</h1><p className="mt-5 text-sm leading-7 text-teal-100/75">Create your account, then complete your patient profile to access your hospital record.</p></div><p className="text-xs text-teal-100/50">Personal health information · Authorized access</p></div>
        <form onSubmit={handleSubmit} className="space-y-5 p-7 sm:p-10">
          <div className="flex items-center gap-3 lg:hidden"><div className="rounded-xl bg-teal-700 p-3 text-white"><HeartPulse size={22} /></div><div><p className="font-bold">CareBridge</p><p className="text-xs text-slate-500">Smart Hospital EHR</p></div></div>
          <div><p className="text-sm font-semibold text-teal-700">Patient registration</p><h2 className="mt-2 text-3xl font-bold tracking-tight">Create account</h2><p className="mt-2 text-sm text-slate-500">Register to create your patient portal account.</p></div>
          {error && <div role="alert" className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}
          <div><label htmlFor="username" className="mb-2 block text-sm font-medium">Username</label><div className="relative"><UserRound className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={18} /><input id="username" autoComplete="username" value={form.username} onChange={(e) => updateField("username", e.target.value)} required className="w-full rounded-xl border border-slate-200 bg-slate-50 py-3 pl-10 pr-3 text-sm outline-none focus:border-teal-600 focus:bg-white focus:ring-4 focus:ring-teal-600/10" placeholder="Choose a username" /></div></div>
          <div><label htmlFor="email" className="mb-2 block text-sm font-medium">Email address</label><div className="relative"><Mail className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={18} /><input id="email" type="email" autoComplete="email" value={form.email} onChange={(e) => updateField("email", e.target.value)} required className="w-full rounded-xl border border-slate-200 bg-slate-50 py-3 pl-10 pr-3 text-sm outline-none focus:border-teal-600 focus:bg-white focus:ring-4 focus:ring-teal-600/10" placeholder="you@example.com" /></div></div>
          <div><label htmlFor="password" className="mb-2 block text-sm font-medium">Password</label><div className="relative"><LockKeyhole className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={18} /><input id="password" type="password" autoComplete="new-password" minLength={8} value={form.password} onChange={(e) => updateField("password", e.target.value)} required className="w-full rounded-xl border border-slate-200 bg-slate-50 py-3 pl-10 pr-3 text-sm outline-none focus:border-teal-600 focus:bg-white focus:ring-4 focus:ring-teal-600/10" placeholder="At least 8 characters" /></div></div>
          <button type="submit" disabled={loading} className="w-full rounded-xl bg-teal-700 px-4 py-3 text-sm font-semibold text-white transition hover:bg-teal-800 disabled:opacity-60">{loading ? "Creating account…" : "Create patient account"}</button>
          <p className="text-center text-sm text-slate-500">Already registered? <Link to="/login" className="font-semibold text-teal-700 hover:text-teal-900">Sign in</Link></p>
        </form>
      </div>
    </div>
  );
}
