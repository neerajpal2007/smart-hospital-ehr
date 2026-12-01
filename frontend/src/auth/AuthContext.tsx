
import {
  createContext,
  useContext,
  useState,
  type ReactNode,
} from "react";

import {
  authApi,
  type AuthResponse,
  type LoginRequest,
  type RegisterRequest,
} from "../api/authApi";

interface AuthContextType {
  user: AuthResponse | null;
  accessToken: string | null;
  isAuthenticated: boolean;
  login: (data: LoginRequest) => Promise<void>;
  register: (data: RegisterRequest) => Promise<void>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(
  undefined
);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthResponse | null>(null);
  const [accessToken, setAccessToken] = useState<string | null>(null);
  const [refreshToken, setRefreshToken] = useState<string | null>(null);

  function saveSession(data: AuthResponse) {
    setUser(data);
    setAccessToken(data.accessToken);
    setRefreshToken(data.refreshToken);
  }

  async function login(data: LoginRequest) {
    const response = await authApi.login(data);
    saveSession(response);
  }

  async function register(data: RegisterRequest) {
    const response = await authApi.register(data);
    saveSession(response);
  }

  async function logout() {
    const token = refreshToken;

    // Clear local session even if the server request fails.
    setUser(null);
    setAccessToken(null);
    setRefreshToken(null);

    if (token) {
      try {
        await authApi.logout(token);
      } catch (error) {
        console.error("Server logout failed:", error);
      }
    }
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        accessToken,
        isAuthenticated: Boolean(accessToken),
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth must be used inside AuthProvider");
  }

  return context;
}
