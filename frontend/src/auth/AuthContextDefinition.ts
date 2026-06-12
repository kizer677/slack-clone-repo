import { createContext } from 'react'

export interface AuthUser {
  userId: string
  email: string
  displayName: string
}

export interface AuthContextValue {
  token: string | null
  user: AuthUser | null
  login: (email: string, password: string) => Promise<void>
  register: (email: string, password: string, displayName: string) => Promise<void>
  updateDisplayName: (displayName: string) => Promise<void>
  logout: () => void
}

export const AuthContext = createContext<AuthContextValue | undefined>(undefined)
