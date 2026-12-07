import { createContext, useContext, useState, type ReactNode } from 'react';
import { api, session } from '../api';
import type { Role, User } from '../types';

const STORAGE_KEY = 'surgiflow-session';

interface AuthState {
  user: User | null;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthState | null>(null);

function restore(): User | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    const saved = JSON.parse(raw) as { user: User; token: string };
    session.user = saved.user;
    session.token = saved.token;
    return saved.user;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(restore);

  async function login(email: string, password: string) {
    const result = await api.login(email, password);
    session.user = result.user;
    session.token = result.token;
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(result)); } catch { /* ignore */ }
    setUser(result.user);
  }

  function logout() {
    void api.logout().catch(() => undefined);
    session.user = null;
    session.token = null;
    try { localStorage.removeItem(STORAGE_KEY); } catch { /* ignore */ }
    setUser(null);
  }

  return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>;
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth(): AuthState {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}

/** UI permission rules. The backend checks the same rules again (never trust the UI alone). */
const permissions = {
  createCase: ['SURGEON', 'SCHEDULER'],
  cancelCase: ['SURGEON', 'SCHEDULER'],
  schedule: ['SCHEDULER'],
  viewResources: ['SCHEDULER', 'ADMIN'],
  viewAudit: ['SCHEDULER', 'ADMIN'],
  manageUsers: ['ADMIN'],
} satisfies Record<string, Role[]>;

export type Permission = keyof typeof permissions;

// eslint-disable-next-line react-refresh/only-export-components
export function can(user: User | null, permission: Permission): boolean {
  return !!user && (permissions[permission] as Role[]).includes(user.role);
}

export const roleLabel: Record<Role, string> = {
  SCHEDULER: 'OR Scheduler',
  SURGEON: 'Surgeon',
  ANESTHESIA: 'Anesthesia team',
  NURSE: 'Nursing staff',
  ADMIN: 'Department admin',
};
