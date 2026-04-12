import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode
} from 'react';
import { login, type AuthSession, type LoginCredentials, getLandingPathForRole } from '../api/auth';
import { setApiAuthToken } from '../api/client';

export const AUTH_STORAGE_KEY = 'intelligent-examination-system.auth';

type StoredAuthSession = AuthSession;

interface AuthContextValue {
  session: AuthSession | null;
  token: string | null;
  role: AuthSession['role'] | null;
  isAuthenticated: boolean;
  landingPath: string;
  signIn: (credentials: LoginCredentials) => Promise<AuthSession>;
  signOut: () => void;
  setSession: (session: AuthSession | null) => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

function isAuthSession(value: unknown): value is StoredAuthSession {
  if (!value || typeof value !== 'object') {
    return false;
  }

  const candidate = value as Partial<StoredAuthSession>;

  return (
    typeof candidate.userId === 'number' &&
    typeof candidate.username === 'string' &&
    (candidate.role === 'admin' || candidate.role === 'teacher' || candidate.role === 'student') &&
    typeof candidate.token === 'string'
  );
}

function readStoredSession() {
  if (typeof window === 'undefined') {
    return null;
  }

  const serializedSession = window.localStorage.getItem(AUTH_STORAGE_KEY);

  if (!serializedSession) {
    return null;
  }

  try {
    const parsedSession: unknown = JSON.parse(serializedSession);
    return isAuthSession(parsedSession) ? parsedSession : null;
  } catch {
    return null;
  }
}

function persistSession(session: AuthSession | null) {
  if (typeof window === 'undefined') {
    return;
  }

  if (!session) {
    window.localStorage.removeItem(AUTH_STORAGE_KEY);
    return;
  }

  window.localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session));
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<AuthSession | null>(() => readStoredSession());

  useEffect(() => {
    persistSession(session);
    setApiAuthToken(session?.token ?? null);
  }, [session]);

  const value = useMemo<AuthContextValue>(
    () => ({
      session,
      token: session?.token ?? null,
      role: session?.role ?? null,
      isAuthenticated: session !== null,
      landingPath: getLandingPathForRole(session?.role),
      signIn: async (credentials: LoginCredentials) => {
        const nextSession = await login(credentials);
        setSession(nextSession);
        return nextSession;
      },
      signOut: () => {
        setSession(null);
      },
      setSession
    }),
    [session]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuthContext() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error('useAuthContext must be used within AuthProvider');
  }

  return context;
}

export type { AuthSession };
