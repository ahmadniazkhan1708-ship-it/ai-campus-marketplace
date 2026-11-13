import type { ReactNode } from 'react'
import { Navigate } from 'react-router'
import { useAuth } from '../auth/AuthContext.ts'
import type { UserRole } from '../auth/sessionUser.ts'

export function RequireRole({ role, children }: { role: UserRole; children: ReactNode }) {
  const { user } = useAuth()
  if (user === null) {
    return <Navigate to="/login" replace />
  }
  if (user.role !== role) {
    return <Navigate to="/" replace />
  }
  return children
}
