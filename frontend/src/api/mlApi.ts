export interface ReadmissionPrediction {
  id?: string;
  patientId?: string;
  prediction: number;
  predictionLabel: string;
  readmissionProbability: number;
  readmissionProbabilityPercent: number;
  threshold: number;
  model: string;
  disclaimer: string;
  createdAt?: string;
}

export async function requestJson<T>(
  apiFetch: (url: string, options?: RequestInit) => Promise<Response>,
  url: string,
  options: RequestInit = {},
): Promise<T> {
  const response = await apiFetch(url, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...options.headers,
    },
  });

  if (!response.ok) {
    const body = await response.text();
    let message = body || `Request failed (${response.status})`;
    try {
      const parsed = JSON.parse(body) as { message?: string; detail?: string };
      message = parsed.message || parsed.detail || message;
    } catch {
      // Preserve plain-text server errors.
    }
    throw new Error(message);
  }

  return response.json() as Promise<T>;
}

export async function createReadmissionPrediction(
  apiFetch: (url: string, options?: RequestInit) => Promise<Response>,
  patientId: string,
  features: Record<string, unknown>,
  threshold: number,
) {
  return requestJson<ReadmissionPrediction>(
    apiFetch,
    `/api/v1/ml/readmission/patients/${encodeURIComponent(patientId)}/predict`,
    {
      method: "POST",
      body: JSON.stringify({ features, threshold }),
    },
  );
}

export async function getReadmissionHistory(
  apiFetch: (url: string, options?: RequestInit) => Promise<Response>,
  patientId: string,
) {
  return requestJson<ReadmissionPrediction[]>(
    apiFetch,
    `/api/v1/ml/readmission/patients/${encodeURIComponent(patientId)}/history`,
  );
}
