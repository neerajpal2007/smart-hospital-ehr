import {
  createContext,
  useContext,
  useEffect,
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
  loading: boolean;
  apiFetch: (url: string, options?: RequestInit) => Promise<Response>;
  login: (data: LoginRequest) => Promise<void>;
  register: (data: RegisterRequest) => Promise<void>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthResponse | null>(null);
  const [accessToken, setAccessToken] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  function saveSession(data: AuthResponse) {
    setUser(data);
    setAccessToken(data.accessToken);
  }
  async function apiFetch(
    url: string,
    options: RequestInit = {},
  ): Promise<Response> {
    const sendRequest = (token: string | null) => {
      const headers = new Headers(options.headers);

      if (token) {
        headers.set("Authorization", `Bearer ${token}`);
      }

      return fetch(url, {
        ...options,
        headers,
      });
    };

    let response = await sendRequest(accessToken);

    if (response.status === 401) {
      try {
        const refreshed = await authApi.refresh();
        saveSession(refreshed);
        response = await sendRequest(refreshed.accessToken);
      } catch {
        setUser(null);
        setAccessToken(null);
        throw new Error("Your session has expired. Please log in again.");
      }
    }

    return response;
  }

  useEffect(() => {
    let active = true;

    authApi
      .refresh()
      .then((response) => {
        if (active) saveSession(response);
      })
      .catch(() => {
        if (active) {
          setUser(null);
          setAccessToken(null);
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  async function login(data: LoginRequest) {
    const response = await authApi.login(data);
    saveSession(response);
  }

  async function register(data: RegisterRequest) {
    const response = await authApi.register(data);
    saveSession(response);
  }

  async function logout() {
    try {
      await authApi.logout();
    } finally {
      setUser(null);
      setAccessToken(null);
    }
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        accessToken,
        isAuthenticated: Boolean(accessToken),
        loading,
        login,
        register,
        logout,
        apiFetch,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth must be used inside AuthProvider");
  }

  return context;
}
