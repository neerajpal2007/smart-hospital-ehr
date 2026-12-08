import { useEffect, useState, type ReactNode } from "react";
import {
  Search,
  UserRound,
  FileText,
  Phone,
  Mail,
  MapPin,
  CalendarDays,
  LoaderCircle,
  UserPlus,
} from "lucide-react";
import { useAuth } from "../auth/AuthContext";
import {
  createMyPatientProfile,
  getMyPatientProfile,
  getPatientProfile,
  type PatientProfile,
} from "../api/patientApi";
import AppLayout from "../components/AppLayout";

const emptyProfile = {
  firstName: "",
  lastName: "",
  dateOfBirth: "",
  gender: "PREFER_NOT_TO_SAY",
  phone: "",
  address: "",
  emergencyContactName: "",
  emergencyContactPhone: "",
};

export default function Patients() {
  const { user, apiFetch } = useAuth();
  const [patientId, setPatientId] = useState("");
  const [patient, setPatient] = useState<PatientProfile | null>(null);
  const [loading, setLoading] = useState(user?.role === "PATIENT");
  const [error, setError] = useState("");
  const [profileMissing, setProfileMissing] = useState(false);
  const [creating, setCreating] = useState(false);
  const [profileForm, setProfileForm] = useState(emptyProfile);

  async function loadPatient(id?: string) {
    setError("");
    setProfileMissing(false);
    setLoading(true);
    try {
      const result =
        user?.role === "PATIENT"
          ? await getMyPatientProfile(apiFetch)
          : await getPatientProfile(apiFetch, (id || patientId).trim());
      setPatient(result);
      setPatientId(result.id);
    } catch (err) {
      const message =
        err instanceof Error ? err.message : "Unable to load patient record";
      setPatient(null);
      setError(message);
      setProfileMissing(
        user?.role === "PATIENT" && message.toLowerCase().includes("not found"),
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (user?.role !== "PATIENT") return;

    let active = true;

    // Defer the request until after the effect has completed.
    void Promise.resolve().then(() => {
      if (active) {
        void loadPatient();
      }
    });

    return () => {
      active = false;
    };

    // The initial patient lookup should run once when the authenticated role is known.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user?.role]);

  async function handleCreateProfile(event: React.FormEvent) {
    event.preventDefault();
    setError("");
    setCreating(true);
    try {
      const created = await createMyPatientProfile(apiFetch, profileForm);
      setPatient(created);
      setPatientId(created.id);
      setProfileMissing(false);
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Unable to create patient profile",
      );
    } finally {
      setCreating(false);
    }
  }

  return (
    <AppLayout>
      <div className="mb-8">
        <p className="text-sm font-medium text-teal-700">Patient management</p>
        <h1 className="mt-1 text-3xl font-bold tracking-tight">
          Patient records
        </h1>
        <p className="mt-2 text-sm text-slate-500">
          View demographic and contact information from the hospital record.
        </p>
      </div>

      {user?.role !== "PATIENT" && (
        <form
          onSubmit={(e) => {
            e.preventDefault();
            void loadPatient();
          }}
          className="mb-6 flex flex-col gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-sm sm:flex-row"
        >
          <div className="relative flex-1">
            <Search
              className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
              size={18}
            />
            <input
              value={patientId}
              onChange={(e) => setPatientId(e.target.value)}
              placeholder="Enter patient UUID"
              className="w-full rounded-xl border border-slate-200 bg-slate-50 py-3 pl-10 pr-4 text-sm outline-none transition focus:border-teal-600 focus:ring-4 focus:ring-teal-600/10"
              required
            />
          </div>
          <button
            disabled={loading}
            className="inline-flex items-center justify-center gap-2 rounded-xl bg-teal-700 px-5 py-3 text-sm font-semibold text-white hover:bg-teal-800 disabled:opacity-60"
          >
            <Search size={17} />
            Find patient
          </button>
        </form>
      )}

      {error && !profileMissing && (
        <div
          role="alert"
          className="mb-5 rounded-xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-700"
        >
          {error}
        </div>
      )}
      {loading && (
        <div className="flex items-center gap-2 py-12 text-sm text-slate-500">
          <LoaderCircle className="animate-spin" size={18} />
          Loading patient record…
        </div>
      )}

      {profileMissing && user?.role === "PATIENT" && !loading && (
        <form
          onSubmit={handleCreateProfile}
          className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
        >
          <div className="mb-6 flex items-center gap-3">
            <div className="rounded-xl bg-teal-50 p-3 text-teal-700">
              <UserPlus size={21} />
            </div>
            <div>
              <h2 className="font-semibold">Complete your patient profile</h2>
              <p className="mt-1 text-sm text-slate-500">
                Your account is ready. Add your profile details to create your
                hospital record.
              </p>
            </div>
          </div>
          {error && (
            <div
              role="alert"
              className="mb-4 rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700"
            >
              {error}
            </div>
          )}
          <div className="grid gap-4 sm:grid-cols-2">
            <Field label="First name">
              <input
                required
                maxLength={80}
                value={profileForm.firstName}
                onChange={(e) =>
                  setProfileForm({ ...profileForm, firstName: e.target.value })
                }
                className={fieldClass}
              />
            </Field>
            <Field label="Last name">
              <input
                required
                maxLength={80}
                value={profileForm.lastName}
                onChange={(e) =>
                  setProfileForm({ ...profileForm, lastName: e.target.value })
                }
                className={fieldClass}
              />
            </Field>
            <Field label="Date of birth">
              <input
                type="date"
                value={profileForm.dateOfBirth}
                onChange={(e) =>
                  setProfileForm({
                    ...profileForm,
                    dateOfBirth: e.target.value,
                  })
                }
                className={fieldClass}
              />
            </Field>
            <Field label="Gender">
              <select
                value={profileForm.gender}
                onChange={(e) =>
                  setProfileForm({ ...profileForm, gender: e.target.value })
                }
                className={fieldClass}
              >
                <option value="PREFER_NOT_TO_SAY">Prefer not to say</option>
                <option value="FEMALE">Female</option>
                <option value="MALE">Male</option>
                <option value="OTHER">Other</option>
              </select>
            </Field>
            <Field label="Phone">
              <input
                value={profileForm.phone}
                onChange={(e) =>
                  setProfileForm({ ...profileForm, phone: e.target.value })
                }
                className={fieldClass}
                placeholder="+91…"
              />
            </Field>
            <Field label="Address">
              <input
                value={profileForm.address}
                onChange={(e) =>
                  setProfileForm({ ...profileForm, address: e.target.value })
                }
                className={fieldClass}
              />
            </Field>
            <Field label="Emergency contact name">
              <input
                value={profileForm.emergencyContactName}
                onChange={(e) =>
                  setProfileForm({
                    ...profileForm,
                    emergencyContactName: e.target.value,
                  })
                }
                className={fieldClass}
              />
            </Field>
            <Field label="Emergency contact phone">
              <input
                value={profileForm.emergencyContactPhone}
                onChange={(e) =>
                  setProfileForm({
                    ...profileForm,
                    emergencyContactPhone: e.target.value,
                  })
                }
                className={fieldClass}
              />
            </Field>
          </div>
          <button
            disabled={creating}
            className="mt-6 inline-flex items-center gap-2 rounded-xl bg-teal-700 px-5 py-3 text-sm font-semibold text-white hover:bg-teal-800 disabled:opacity-60"
          >
            {creating ? (
              <LoaderCircle className="animate-spin" size={17} />
            ) : (
              <UserPlus size={17} />
            )}
            {creating ? "Saving profile…" : "Create patient profile"}
          </button>
        </form>
      )}

      {!loading && !patient && !error && !profileMissing && (
        <div className="rounded-2xl border border-dashed border-slate-300 bg-white px-6 py-14 text-center">
          <UserRound className="mx-auto text-slate-300" size={34} />
          <p className="mt-3 font-semibold">No patient selected</p>
          <p className="mt-1 text-sm text-slate-500">
            {user?.role === "PATIENT"
              ? "Your patient profile is not available yet."
              : "Enter a patient UUID above to view the record."}
          </p>
        </div>
      )}

      {patient && (
        <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
          <div className="flex flex-col gap-4 bg-gradient-to-r from-teal-800 to-teal-700 p-6 text-white sm:flex-row sm:items-center sm:justify-between">
            <div className="flex items-center gap-4">
              <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-white/15">
                <UserRound size={28} />
              </div>
              <div>
                <p className="text-sm text-teal-100">Patient profile</p>
                <h2 className="text-2xl font-bold">
                  {patient.firstName} {patient.lastName}
                </h2>
                <p className="mt-1 text-xs text-teal-100">
                  MRN · {patient.medicalRecordNumber}
                </p>
              </div>
            </div>
            <div className="rounded-xl bg-white/10 px-4 py-2 text-sm">
              <span className="text-teal-100">Patient ID</span>
              <p className="font-mono text-xs">{patient.id}</p>
            </div>
          </div>
          <div className="grid gap-6 p-6 md:grid-cols-2">
            <Info
              icon={<Mail size={17} />}
              label="Email"
              value={patient.email}
            />
            <Info
              icon={<Phone size={17} />}
              label="Phone"
              value={patient.phone}
            />
            <Info
              icon={<CalendarDays size={17} />}
              label="Date of birth"
              value={patient.dateOfBirth}
            />
            <Info
              icon={<UserRound size={17} />}
              label="Gender"
              value={patient.gender}
            />
            <Info
              icon={<MapPin size={17} />}
              label="Address"
              value={patient.address}
            />
            <Info
              icon={<FileText size={17} />}
              label="Emergency contact"
              value={[
                patient.emergencyContactName,
                patient.emergencyContactPhone,
              ]
                .filter(Boolean)
                .join(" · ")}
            />
          </div>
        </div>
      )}
    </AppLayout>
  );
}

const fieldClass =
  "w-full rounded-xl border border-slate-200 bg-slate-50 px-3 py-3 text-sm outline-none focus:border-teal-600 focus:bg-white focus:ring-4 focus:ring-teal-600/10";

function Field({ label, children }: { label: string; children: ReactNode }) {
  return (
    <label className="block">
      <span className="mb-2 block text-sm font-medium text-slate-700">
        {label}
      </span>
      {children}
    </label>
  );
}

function Info({
  icon,
  label,
  value,
}: {
  icon: ReactNode;
  label: string;
  value: string | null | undefined;
}) {
  return (
    <div className="flex gap-3">
      <div className="mt-0.5 text-teal-700">{icon}</div>
      <div>
        <p className="text-xs font-semibold uppercase tracking-wide text-slate-400">
          {label}
        </p>
        <p className="mt-1 text-sm font-medium text-slate-800">
          {value || "Not provided"}
        </p>
      </div>
    </div>
  );
}
