import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { ApiError, login as loginRequest, logout as logoutRequest, register as registerRequest, setUnauthorizedHandler, type RegisterInput } from '../api/client.ts'
import { AuthContext, type LoginInput } from './AuthContext.ts'
import { readStoredUser, writeStoredUser, type SessionUser } from './sessionUser.ts'

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<SessionUser | null>(() => readStoredUser())

  const persist = useCallback((next: SessionUser | null) => {
    writeStoredUser(next)
    setUser(next)
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(() => persist(null))
    return () => setUnauthorizedHandler(null)
  }, [persist])

  const login = useCallback(async (input: LoginInput) => {
    const next = await loginRequest(input)
    persist(next)
    return next
  }, [persist])

  const register = useCallback(async (input: RegisterInput) => {
    return registerRequest(input)
  }, [])

  const logout = useCallback(async () => {
    try {
      await logoutRequest()
    } catch (error) {
      if (!(error instanceof ApiError) || error.status !== 401) {
        throw error
      }
    }
    persist(null)
  }, [persist])

  const value = useMemo(() => ({ user, login, register, logout }), [user, login, register, logout])

  return <AuthContext value={value}>{children}</AuthContext>
}
