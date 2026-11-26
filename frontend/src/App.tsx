
import { useEffect, useState } from "react";

type HealthResponse = {
  status: string;
  application: string;
  backend: string;
};

function App() {
  const [health, setHealth] = useState<HealthResponse | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    fetch("/api/v1/health")
      .then((response) => {
        if (!response.ok) {
          throw new Error("Backend request failed");
        }
        return response.json();
      })
      .then(setHealth)
      .catch((err: Error) => setError(err.message));
  }, []);

  return (
    <main className="min-h-screen bg-slate-950 text-white flex items-center justify-center p-6">
      <section className="max-w-xl w-full rounded-xl border border-slate-700 bg-slate-900 p-8">
        <h1 className="text-3xl font-bold">
          Smart Hospital EHR System
        </h1>

        <p className="mt-3 text-slate-300">
          Phase 1 — Project setup
        </p>

        {health && (
          <div className="mt-6 rounded-lg bg-slate-800 p-4">
            <p>Backend status: {health.status}</p>
            <p>Application: {health.application}</p>
            <p>Technology: {health.backend}</p>
          </div>
        )}

        {error && (
          <p className="mt-6 text-red-400">
            Backend connection error: {error}
          </p>
        )}
      </section>
    </main>
  );
}

export default App;
