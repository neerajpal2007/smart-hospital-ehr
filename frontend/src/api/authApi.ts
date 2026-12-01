
const API_URL = "/api/v1/auth";

export type Role = "ADMIN" | "DOCTOR" | "RECEPTIONIST" | "PATIENT";

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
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
  body: unknown
): Promise<T> {
  const response = await fetch(`${API_URL}${endpoint}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(body),
  });

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || `Request failed: ${response.status}`);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

export const authApi = {
  login: (data: LoginRequest) =>
    request<AuthResponse>("/login", data),

  register: (data: RegisterRequest) =>
    request<AuthResponse>("/register", data),

  refresh: (refreshToken: string) =>
    request<AuthResponse>("/refresh", { refreshToken }),

  logout: (refreshToken: string) =>
    request<void>("/logout", { refreshToken }),
};
