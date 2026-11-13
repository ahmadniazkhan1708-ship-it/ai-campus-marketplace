import { createContext, useContext } from 'react'
import type { LoginInput, RegisterInput } from '../api/client.ts'
import type { SessionUser } from './sessionUser.ts'

export type { LoginInput }

export type AuthContextValue = {
  user: SessionUser | null
  login: (input: LoginInput) => Promise<SessionUser>
  register: (input: RegisterInput) => Promise<SessionUser>
  logout: () => Promise<void>
}

export const AuthContext = createContext<AuthContextValue | null>(null)

export function useAuth(): AuthContextValue {
  const value = useContext(AuthContext)
  if (value === null) {
    throw new Error('useAuth must be used within AuthProvider')
  }
  return value
}
