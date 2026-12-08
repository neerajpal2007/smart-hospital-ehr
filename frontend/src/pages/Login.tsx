import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { HeartPulse, LockKeyhole, UserRound } from "lucide-react";
import { useAuth } from "../auth/AuthContext";

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      await login({ username, password });
      navigate("/dashboard", { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Login failed");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="relative flex min-h-screen items-center justify-center overflow-hidden bg-slate-950 px-4 py-12">
      <div className="absolute inset-0 bg-[radial-gradient(ellipse_at_top_right,_var(--tw-gradient-stops))] from-teal-900/70 via-slate-950 to-slate-950" />
      <div className="relative grid w-full max-w-5xl overflow-hidden rounded-3xl border border-white/10 bg-white shadow-2xl lg:grid-cols-2">
        <div className="hidden flex-col justify-between bg-gradient-to-br from-teal-900 to-slate-950 p-10 text-white lg:flex">
          <div className="flex items-center gap-3"><div className="rounded-xl bg-white/10 p-3"><HeartPulse size={25} /></div><div><p className="text-lg font-bold">CareBridge</p><p className="text-xs text-teal-100/70">Smart Hospital EHR</p></div></div>
          <div><p className="text-sm font-semibold uppercase tracking-[0.2em] text-teal-200">Connected care</p><h1 className="mt-4 text-4xl font-bold leading-tight">One workspace for better hospital coordination.</h1><p className="mt-5 max-w-sm text-sm leading-7 text-teal-100/75">Secure access to patient records and hospital workflows for authorized care teams and patients.</p></div>
          <p className="text-xs text-teal-100/50">Authorized users only · Secure sign in</p>
        </div>
        <form onSubmit={handleSubmit} className="space-y-6 p-7 sm:p-10">
          <div className="mb-8 lg:hidden"><div className="flex items-center gap-3"><div className="rounded-xl bg-teal-700 p-3 text-white"><HeartPulse size={23} /></div><div><p className="font-bold">CareBridge</p><p className="text-xs text-slate-500">Smart Hospital EHR</p></div></div></div>
          <div><p className="text-sm font-semibold text-teal-700">Welcome back</p><h2 className="mt-2 text-3xl font-bold tracking-tight text-slate-900">Sign in</h2><p className="mt-2 text-sm text-slate-500">Use your hospital account to continue.</p></div>
          {error && <div role="alert" className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}
          <div><label htmlFor="username" className="mb-2 block text-sm font-medium text-slate-700">Username</label><div className="relative"><UserRound className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={18} /><input id="username" autoComplete="username" value={username} onChange={(e) => setUsername(e.target.value)} required className="w-full rounded-xl border border-slate-200 bg-slate-50 py-3 pl-10 pr-3 text-sm outline-none transition focus:border-teal-600 focus:bg-white focus:ring-4 focus:ring-teal-600/10" placeholder="Enter your username" /></div></div>
          <div><label htmlFor="password" className="mb-2 block text-sm font-medium text-slate-700">Password</label><div className="relative"><LockKeyhole className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={18} /><input id="password" type="password" autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} required className="w-full rounded-xl border border-slate-200 bg-slate-50 py-3 pl-10 pr-3 text-sm outline-none transition focus:border-teal-600 focus:bg-white focus:ring-4 focus:ring-teal-600/10" placeholder="Enter your password" /></div></div>
          <button type="submit" disabled={loading} className="w-full rounded-xl bg-teal-700 px-4 py-3 text-sm font-semibold text-white shadow-sm transition hover:bg-teal-800 disabled:cursor-not-allowed disabled:opacity-60">{loading ? "Signing in…" : "Sign in to workspace"}</button>
          <p className="text-center text-sm text-slate-500">New patient? <Link to="/register" className="font-semibold text-teal-700 hover:text-teal-900">Create an account</Link></p>
          <p className="text-center text-xs text-slate-400">Your session is protected by hospital authentication.</p>
        </form>
      </div>
    </div>
  );
}
