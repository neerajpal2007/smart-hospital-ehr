import { useState } from "react";
import { Activity, AlertTriangle, ArrowUpRight, Clock3, LoaderCircle, ShieldCheck, Sparkles } from "lucide-react";
import { useAuth } from "../auth/AuthContext";
import { createReadmissionPrediction, getReadmissionHistory, type ReadmissionPrediction } from "../api/mlApi";
import AppLayout from "../components/AppLayout";

const sampleShape = `{
  "race": "Caucasian",
  "gender": "Male",
  "age": "[50-60]",
  "weight": null,
  "admission_type_id": 1,
  "discharge_disposition_id": 1,
  "admission_source_id": 7,
  "time_in_hospital": 4,
  "payer_code": "MC",
  "medical_specialty": "InternalMedicine",
  "num_lab_procedures": 40,
  "num_procedures": 1,
  "num_medications": 12,
  "number_outpatient": 0,
  "number_emergency": 0,
  "number_inpatient": 0,
  "diag_1": "250.83",
  "diag_2": "401",
  "diag_3": "276",
  "number_diagnoses": 5,
  "max_glu_serum": "None",
  "A1Cresult": "None",
  "metformin": "No",
  "repaglinide": "No",
  "nateglinide": "No",
  "chlorpropamide": "No",
  "glimepiride": "No",
  "acetohexamide": "No",
  "glipizide": "No",
  "glyburide": "No",
  "tolbutamide": "No",
  "pioglitazone": "No",
  "rosiglitazone": "No",
  "acarbose": "No",
  "miglitol": "No",
  "troglitazone": "No",
  "tolazamide": "No",
  "examide": "No",
  "citoglipton": "No",
  "insulin": "No",
  "glyburide-metformin": "No",
  "glipizide-metformin": "No",
  "glimepiride-pioglitazone": "No",
  "metformin-rosiglitazone": "No",
  "metformin-pioglitazone": "No",
  "change": "No",
  "diabetesMed": "No"
}`;

export default function Readmission() {
  const { apiFetch } = useAuth();
  const [patientId, setPatientId] = useState("");
  const [featuresText, setFeaturesText] = useState("");
  const [threshold, setThreshold] = useState("0.5");
  const [result, setResult] = useState<ReadmissionPrediction | null>(null);
  const [history, setHistory] = useState<ReadmissionPrediction[]>([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [historyLoading, setHistoryLoading] = useState(false);

  async function submitPrediction(event: React.FormEvent) {
    event.preventDefault();
    setError("");
    setResult(null);
    setLoading(true);
    try {
      const parsed = JSON.parse(featuresText) as unknown;
      if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
        throw new Error("Features must be a JSON object.");
      }
      const cutoff = Number(threshold);
      if (!Number.isFinite(cutoff) || cutoff < 0 || cutoff > 1) {
        throw new Error("Threshold must be between 0 and 1.");
      }
      const prediction = await createReadmissionPrediction(apiFetch, patientId.trim(), parsed as Record<string, unknown>, cutoff);
      setResult(prediction);
      await loadHistory(patientId.trim());
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to generate prediction");
    } finally {
      setLoading(false);
    }
  }

  async function loadHistory(id = patientId.trim()) {
    if (!id) return;
    setHistoryLoading(true);
    try {
      setHistory(await getReadmissionHistory(apiFetch, id));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load prediction history");
    } finally {
      setHistoryLoading(false);
    }
  }

  return (
    <AppLayout>
      <div className="mb-8">
        <p className="text-sm font-medium text-teal-700">Clinical analytics · Research prototype</p>
        <h1 className="mt-1 text-3xl font-bold tracking-tight">Readmission risk prediction</h1>
        <p className="mt-2 max-w-2xl text-sm leading-6 text-slate-500">Submit an encounter feature set to the machine-learning service and save its output to the selected patient's record.</p>
      </div>

      <div className="mb-6 flex gap-3 rounded-2xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900"><AlertTriangle className="mt-0.5 shrink-0" size={19} /><p><strong>Research use only.</strong> This model uses a historical US diabetes dataset. It is not clinically validated, is not validated for Indian hospital populations, and must not be used to diagnose or make treatment decisions.</p></div>

      <div className="grid gap-6 xl:grid-cols-[minmax(0,1.25fr)_minmax(320px,0.75fr)]">
        <form onSubmit={submitPrediction} className="space-y-5 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:p-6">
          <div className="flex items-center gap-2"><div className="rounded-lg bg-teal-50 p-2 text-teal-700"><Sparkles size={18} /></div><div><h2 className="font-semibold">New prediction</h2><p className="text-xs text-slate-500">All 47 model feature fields are required by the current model pipeline.</p></div></div>
          <div><label className="mb-2 block text-sm font-medium">Patient UUID</label><input value={patientId} onChange={(e) => setPatientId(e.target.value)} placeholder="Paste patient ID from Patient records" className="w-full rounded-xl border border-slate-200 bg-slate-50 px-3 py-3 text-sm outline-none focus:border-teal-600 focus:ring-4 focus:ring-teal-600/10" required /></div>
          <div><div className="mb-2 flex items-center justify-between"><label className="text-sm font-medium">Encounter features (JSON)</label><button type="button" onClick={() => setFeaturesText(sampleShape)} className="text-xs font-semibold text-teal-700 hover:text-teal-900">Load synthetic example</button></div><textarea value={featuresText} onChange={(e) => setFeaturesText(e.target.value)} placeholder="Paste the 47 feature fields as a JSON object…" rows={18} spellCheck={false} className="w-full rounded-xl border border-slate-200 bg-slate-950 px-4 py-3 font-mono text-xs leading-5 text-slate-100 outline-none focus:border-teal-500 focus:ring-4 focus:ring-teal-600/10" required /></div>
          <div><label className="mb-2 block text-sm font-medium">Classification threshold</label><input type="number" min="0" max="1" step="0.01" value={threshold} onChange={(e) => setThreshold(e.target.value)} className="w-full rounded-xl border border-slate-200 bg-slate-50 px-3 py-3 text-sm outline-none focus:border-teal-600 focus:ring-4 focus:ring-teal-600/10" /></div>
          {error && <div role="alert" className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}
          <button disabled={loading} className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-teal-700 px-5 py-3 text-sm font-semibold text-white hover:bg-teal-800 disabled:opacity-60">{loading ? <LoaderCircle className="animate-spin" size={18} /> : <Activity size={18} />}{loading ? "Generating prediction…" : "Generate and save prediction"}</button>
        </form>

        <div className="space-y-6">
          <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="flex items-center gap-2"><ShieldCheck className="text-teal-700" size={19} /><h2 className="font-semibold">Latest result</h2></div>
            {!result ? <div className="py-10 text-center"><Activity className="mx-auto text-slate-300" size={32} /><p className="mt-3 text-sm font-medium text-slate-600">No prediction generated</p><p className="mt-1 text-xs text-slate-400">Your result will appear here.</p></div> : <div className="mt-5">
              <div className="flex items-end justify-between"><div><p className="text-xs font-semibold uppercase tracking-wide text-slate-400">Readmission probability</p><p className="mt-1 text-4xl font-bold tracking-tight text-slate-900">{result.readmissionProbabilityPercent.toFixed(1)}<span className="text-xl text-slate-400">%</span></p></div><span className={`rounded-full px-3 py-1 text-xs font-semibold ${result.prediction === 1 ? "bg-amber-100 text-amber-800" : "bg-teal-100 text-teal-800"}`}>{result.predictionLabel.replaceAll("_", " ")}</span></div>
              <div className="mt-4 h-2 overflow-hidden rounded-full bg-slate-100"><div className="h-full rounded-full bg-teal-600" style={{ width: `${Math.min(100, Math.max(0, result.readmissionProbabilityPercent))}%` }} /></div>
              <p className="mt-4 text-xs leading-5 text-slate-500">{result.disclaimer}</p>
              <p className="mt-2 text-xs text-slate-400">Model: {result.model} · Threshold: {result.threshold}</p>
            </div>}
          </section>

          <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between gap-3"><div className="flex items-center gap-2"><Clock3 className="text-teal-700" size={18} /><h2 className="font-semibold">Prediction history</h2></div><button type="button" onClick={() => void loadHistory()} disabled={!patientId.trim() || historyLoading} className="text-xs font-semibold text-teal-700 hover:text-teal-900 disabled:opacity-40">{historyLoading ? "Loading…" : "Refresh"}</button></div>
            {!history.length ? <p className="py-8 text-center text-sm text-slate-400">No saved predictions loaded.</p> : <div className="mt-4 space-y-3">{history.map((item) => <div key={item.id} className="rounded-xl bg-slate-50 p-3"><div className="flex items-center justify-between gap-2"><span className="text-sm font-semibold">{item.readmissionProbabilityPercent.toFixed(1)}% probability</span><span className="text-[11px] text-slate-500">{item.predictionLabel.replaceAll("_", " ")}</span></div><p className="mt-1 text-xs text-slate-400">{item.createdAt ? new Date(item.createdAt).toLocaleString() : item.id}</p></div>)}</div>}
          </section>
          <div className="flex items-start gap-2 rounded-xl bg-slate-100 p-4 text-xs leading-5 text-slate-500"><ArrowUpRight className="mt-0.5 shrink-0" size={15} />Predictions are stored against the patient UUID. Confirm patient identity and data quality before submitting any record.</div>
        </div>
      </div>
    </AppLayout>
  );
}
