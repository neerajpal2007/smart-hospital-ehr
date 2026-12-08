const PATIENT_API = "/api/v1/patients";

export interface PatientProfile {
  id: string;
  medicalRecordNumber: string;
  userId: string;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  dateOfBirth: string | null;
  gender: string | null;
  phone: string | null;
  address: string | null;
  emergencyContactName: string | null;
  emergencyContactPhone: string | null;
  createdAt: string;
  updatedAt: string;
}

export async function parseApiResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const body = await response.text();
    let message = body || `Request failed (${response.status})`;
    try {
      const parsed = JSON.parse(body) as { message?: string; detail?: string; error?: string };
      message = parsed.message || parsed.detail || parsed.error || message;
    } catch {
      // Keep the response text when the server did not return JSON.
    }
    throw new Error(message);
  }

  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

export async function getMyPatientProfile(apiFetch: (url: string, options?: RequestInit) => Promise<Response>) {
  return parseApiResponse<PatientProfile>(await apiFetch(`${PATIENT_API}/me`));
}

export async function getPatientProfile(
  apiFetch: (url: string, options?: RequestInit) => Promise<Response>,
  patientId: string,
) {
  return parseApiResponse<PatientProfile>(
    await apiFetch(`${PATIENT_API}/${encodeURIComponent(patientId)}`),
  );
}

export interface PatientProfileCreateRequest {
  firstName: string;
  lastName: string;
  dateOfBirth: string | null;
  gender: string;
  phone: string | null;
  address: string | null;
  emergencyContactName: string | null;
  emergencyContactPhone: string | null;
}

export async function createMyPatientProfile(
  apiFetch: (url: string, options?: RequestInit) => Promise<Response>,
  request: PatientProfileCreateRequest,
) {
  return parseApiResponse<PatientProfile>(
    await apiFetch(`${PATIENT_API}/me`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        ...request,
        dateOfBirth: request.dateOfBirth || null,
        phone: request.phone || null,
        address: request.address || null,
        emergencyContactName: request.emergencyContactName || null,
        emergencyContactPhone: request.emergencyContactPhone || null,
      }),
    }),
  );
}
