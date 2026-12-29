import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { authApi, type LoginPayload, type RegisterPayload } from '../api/authApi';
import { setAccessToken, setAuthFailureHandler, triggerSingleRefresh } from '../api/axiosClient';
import { userApi } from '../api/userApi';
import type { AuthUser, Role } from '../types/auth';

interface JwtPayload {
  sub?: string;
  email?: string;
  role?: Role;
  exp?: number;
}

function decodeJwtPayload(token: string): JwtPayload | null {
  try {
    const parts = token.split('.');
    if (parts.length < 2) return null;
    const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
    const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
    return JSON.parse(atob(padded)) as JwtPayload;
  } catch {
    return null;
  }
}

// Module-level singleton prevents React 18 StrictMode double-mount from sending two refresh requests.
let initialRefreshPromise: Promise<string | null> | null = null;

function runInitialSilentRefresh(): Promise<string | null> {
  if (!initialRefreshPromise) {
    initialRefreshPromise = triggerSingleRefresh().catch(() => null);
  }
  return initialRefreshPromise;
}

interface AuthContextValue {
  user: AuthUser | null;
  accessToken: string | null;
  isAuthenticated: boolean;
  isInitializing: boolean;
  hasRole: (role: Role) => boolean;
  login: (payload: LoginPayload) => Promise<AuthUser>;
  register: (payload: RegisterPayload) => Promise<void>;
  logout: () => Promise<void>;
  refreshSession: () => Promise<AuthUser | null>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [tokenState, setTokenState] = useState<string | null>(null);
  const [isInitializing, setIsInitializing] = useState(true);

  const hydrateFromToken = useCallback(async (token: string): Promise<AuthUser | null> => {
    const claims = decodeJwtPayload(token);
    if (!claims?.sub || !claims.email || !claims.role) {
      return null;
    }
    const baseUser: AuthUser = {
      userId: Number(claims.sub),
      email: claims.email,
      role: claims.role,
    };
    setAccessToken(token);
    setTokenState(token);
    setUser(baseUser);

    try {
      const profile = await userApi.getMe();
      const enriched: AuthUser = {
        ...baseUser,
        fullName: profile.fullName,
        avatarUrl: profile.avatarUrl,
      };
      setUser(enriched);
      return enriched;
    } catch {
      return baseUser;
    }
  }, []);

  useEffect(() => {
    setAuthFailureHandler(() => {
      setAccessToken(null);
      setTokenState(null);
      setUser(null);
    });

    let active = true;
    runInitialSilentRefresh().then(async (token) => {
      if (!active) return;
      if (token) {
        await hydrateFromToken(token);
      }
      if (active) {
        setIsInitializing(false);
      }
    });

    return () => {
      active = false;
    };
  }, [hydrateFromToken]);

  const login = useCallback(
    async (payload: LoginPayload): Promise<AuthUser> => {
      const res = await authApi.login(payload);
      const hydrated = await hydrateFromToken(res.accessToken);
      if (!hydrated) {
        throw new Error('Failed to parse authentication token');
      }
      return hydrated;
    },
    [hydrateFromToken],
  );

  const register = useCallback(async (payload: RegisterPayload) => {
    await authApi.register(payload);
  }, []);

  const logout = useCallback(async () => {
    try {
      await authApi.logout();
    } finally {
      setAccessToken(null);
      setTokenState(null);
      setUser(null);
    }
  }, []);

  const refreshSession = useCallback(async (): Promise<AuthUser | null> => {
    try {
      const token = await triggerSingleRefresh();
      return await hydrateFromToken(token);
    } catch {
      setAccessToken(null);
      setTokenState(null);
      setUser(null);
      return null;
    }
  }, [hydrateFromToken]);

  const hasRole = useCallback((role: Role) => user?.role === role, [user]);

  return (
    <AuthContext.Provider
      value={{
        user,
        accessToken: tokenState,
        isAuthenticated: Boolean(user && tokenState),
        isInitializing,
        hasRole,
        login,
        register,
        logout,
        refreshSession,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return ctx;
}
