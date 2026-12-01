
const API_URL = "/api/v1/auth";

export type Role = "ADMIN" | "DOCTOR" | "RECEPTIONIST" | "PATIENT";

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  userId: string;
  username: string;
  email: string;
  role: Role;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

async function request<T>(
  endpoint: string,
  body?: unknown
): Promise<T> {
  const response = await fetch(`${API_URL}${endpoint}`, {
    method: "POST",
    credentials: "include",
    headers: {
      "Content-Type": "application/json",
    },
    ...(body === undefined ? {} : {
      body: JSON.stringify(body),
    }),
  });

  if (!response.ok) {
    throw new Error(`Authentication failed (${response.status})`);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

let refreshPromise: Promise<AuthResponse> | null = null;

function refreshSession(): Promise<AuthResponse> {
  if (!refreshPromise) {
    refreshPromise = request<AuthResponse>("/refresh")
      .finally(() => {
        refreshPromise = null;
      });
  }

  return refreshPromise;
}

export const authApi = {
  login: (data: LoginRequest) =>
    request<AuthResponse>("/login", data),

  register: (data: RegisterRequest) =>
    request<AuthResponse>("/register", data),

  refresh: () => refreshSession(),

  logout: () =>
    request<void>("/logout"),
};
