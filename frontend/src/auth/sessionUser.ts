export type UserRole = 'STUDENT_SHOPPER' | 'CAMPUS_ADMINISTRATOR'

export type SessionUser = {
  id: number
  loginIdentifier: string
  role: UserRole
  displayName: string | null
}

const STORAGE_KEY = 'campusMarketplace.user'

export function isSessionUser(value: unknown): value is SessionUser {
  if (!isRecord(value)) {
    return false
  }
  return (
    Number.isInteger(value.id) &&
    typeof value.loginIdentifier === 'string' &&
    value.loginIdentifier.length > 0 &&
    isUserRole(value.role) &&
    (typeof value.displayName === 'string' || value.displayName === null)
  )
}

export function readStoredUser(): SessionUser | null {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY)
    if (raw === null) {
      return null
    }
    const parsed: unknown = JSON.parse(raw)
    if (!isSessionUser(parsed)) {
      sessionStorage.removeItem(STORAGE_KEY)
      return null
    }
    return parsed
  } catch {
    return null
  }
}

export function writeStoredUser(user: SessionUser | null): void {
  if (user === null) {
    sessionStorage.removeItem(STORAGE_KEY)
    return
  }
  sessionStorage.setItem(STORAGE_KEY, JSON.stringify(user))
}

function isUserRole(value: unknown): value is UserRole {
  return value === 'STUDENT_SHOPPER' || value === 'CAMPUS_ADMINISTRATOR'
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}
