import { useMemo, useState, type ReactNode } from 'react'
import * as authApi from '../api/auth'
import * as usersApi from '../api/users'
import { AuthContext, type AuthContextValue, type AuthUser } from './AuthContextDefinition'

const STORAGE_KEY = 'slack-clone.auth'

interface StoredAuth {
  token: string
  user: AuthUser
}

function loadStoredAuth(): StoredAuth | null {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw) as StoredAuth
  } catch {
    return null
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [auth, setAuth] = useState<StoredAuth | null>(() => loadStoredAuth())

  const persist = (next: StoredAuth | null) => {
    if (next) {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(next))
    } else {
      localStorage.removeItem(STORAGE_KEY)
    }
    setAuth(next)
  }

  const value = useMemo<AuthContextValue>(
    () => ({
      token: auth?.token ?? null,
      user: auth?.user ?? null,
      login: async (email, password) => {
        const response = await authApi.login(email, password)
        persist({
          token: response.token,
          user: {
            userId: response.userId,
            email: response.email,
            displayName: response.displayName,
          },
        })
      },
      register: async (email, password, displayName) => {
        const response = await authApi.register(email, password, displayName)
        persist({
          token: response.token,
          user: {
            userId: response.userId,
            email: response.email,
            displayName: response.displayName,
          },
        })
      },
      // Calls the new PATCH /api/users/me endpoint, then updates the stored
      // user object so every component that reads `user.displayName` refreshes
      // immediately — no page reload or re-login needed.
      updateDisplayName: async (displayName: string) => {
        if (!auth) throw new Error('Not authenticated')
        const response = await usersApi.updateProfile(auth.token, displayName)
        persist({
          token: auth.token,
          user: {
            userId: response.userId,
            email: response.email,
            displayName: response.displayName,
          },
        })
      },
      logout: () => persist(null),
    }),
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [auth],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
