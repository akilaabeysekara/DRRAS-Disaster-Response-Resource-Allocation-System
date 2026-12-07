import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import { useNavigate } from "react-router-dom";
import { api, setUnauthorizedHandler } from "../lib/api";
import { passwordAccepted, PASSWORD_POLICY } from "../lib/passwordPolicy";
import {
  clearSession,
  readSession,
  writeSession,
  type Role,
  type Session,
} from "../lib/session";

type AuthContextValue = {
  session: Session | null;
  login: (email: string, password: string) => Promise<void>;
  register: (input: {
    username: string;
    email: string;
    password: string;
    phone: string;
  }) => Promise<void>;
  logout: () => Promise<void>;
};

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const navigate = useNavigate();
  const [session, setSession] = useState<Session | null>(() => readSession());

  useEffect(() => {
    setUnauthorizedHandler(() => {
      clearSession();
      setSession(null);
      navigate("/login", { replace: true, state: { reason: "Your session is no longer valid. Sign in again." } });
    });
    return () => setUnauthorizedHandler(null);
  }, [navigate]);

  const login = useCallback(async (email: string, password: string) => {
    const data = await api<{ token: string; username: string; role: Role }>("/api/v1/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password }),
    });
    const next: Session = {
      token: data.token,
      username: data.username,
      role: data.role,
      email,
    };
    writeSession(next);
    setSession(next);
  }, []);

  const register = useCallback(async (input: {
    username: string;
    email: string;
    password: string;
    phone: string;
  }) => {
    if (!passwordAccepted(input.password)) {
      throw new Error(PASSWORD_POLICY);
    }
    await api("/api/v1/auth/register", {
      method: "POST",
      body: JSON.stringify(input),
    });
    await login(input.email, input.password);
  }, [login]);

  const logout = useCallback(async () => {
    let failure: Error | null = null;
    try {
      await api("/api/v1/auth/logout", { method: "POST" });
    } catch (error) {
      failure = error instanceof Error ? error : new Error("Logout failed");
    }
    clearSession();
    setSession(null);
    if (failure) {
      throw new Error(`${failure.message} This browser session was cleared.`);
    }
  }, []);

  const value = useMemo(
    () => ({ session, login, register, logout }),
    [session, login, register, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const value = useContext(AuthContext);
  if (!value) {
    throw new Error("useAuth must be used within AuthProvider");
  }
  return value;
}
