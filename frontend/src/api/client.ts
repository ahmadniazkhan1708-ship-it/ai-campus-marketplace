import { isSessionUser, type SessionUser } from '../auth/sessionUser.ts'

const CSRF_PATH = '/api/auth/csrf'
const CSRF_COOKIE = 'XSRF-TOKEN'
const DEFAULT_CSRF_HEADER = 'X-XSRF-TOKEN'
const DEFAULT_API_BASE_URL = 'http://localhost:8080'

export class ApiError extends Error {
  readonly status: number
  readonly error: string | undefined
  readonly details: readonly string[] | undefined

  constructor(status: number, message: string, error?: string, details?: readonly string[]) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.error = error
    this.details = details
  }
}

export type LoginInput = {
  loginIdentifier: string
  password: string
}

export type RegisterInput = {
  loginIdentifier: string
  password: string
  displayName?: string
}

type CsrfToken = {
  headerName: string
  token: string
}

type RequestMethod = 'GET' | 'POST' | 'PUT' | 'DELETE'

let csrfToken: CsrfToken | null = null
let csrfRequest: Promise<CsrfToken> | null = null
let csrfGeneration = 0
let unauthorizedHandler: (() => void) | null = null

export function setUnauthorizedHandler(handler: (() => void) | null): void {
  unauthorizedHandler = handler
}

export async function login(input: LoginInput): Promise<SessionUser> {
  const user = parseSessionUser(await request<unknown>('/api/auth/login', { method: 'POST', body: input }))
  await reloadCsrf()
  return user
}

export async function register(input: RegisterInput): Promise<SessionUser> {
  const body: { loginIdentifier: string; password: string; displayName?: string } = {
    loginIdentifier: input.loginIdentifier,
    password: input.password,
  }
  if (input.displayName !== undefined && input.displayName.trim() !== '') {
    body.displayName = input.displayName
  }
  return parseSessionUser(await request<unknown>('/api/auth/register', { method: 'POST', body }))
}

export async function logout(): Promise<void> {
  await request<unknown>('/api/auth/logout', { method: 'POST' })
  await reloadCsrf()
}

export function get<T>(path: string): Promise<T> {
  return request<T>(path)
}

export function post<T>(path: string, body?: unknown): Promise<T> {
  return request<T>(path, { method: 'POST', body })
}

export function put<T>(path: string, body?: unknown): Promise<T> {
  return request<T>(path, { method: 'PUT', body })
}

export function remove<T>(path: string): Promise<T> {
  return request<T>(path, { method: 'DELETE' })
}

export async function reloadCsrf(): Promise<void> {
  resetCsrf()
  await loadCsrf()
}

async function request<T>(path: string, options: { method?: RequestMethod; body?: unknown } = {}): Promise<T> {
  const method = options.method ?? 'GET'
  const headers = new Headers()
  if (options.body !== undefined) {
    headers.set('Content-Type', 'application/json')
  }
  if (method === 'POST' || method === 'PUT' || method === 'DELETE') {
    const csrf = await loadCsrf()
    headers.set(csrf.headerName, csrf.token)
  }

  const response = await fetch(resolveUrl(path), {
    method,
    headers,
    body: options.body === undefined ? undefined : JSON.stringify(options.body),
    credentials: 'include',
  })

  if (response.status === 204) {
    return undefined as T
  }

  const payload = await readPayload(response)
  if (!response.ok) {
    const apiError = toApiError(response.status, payload)
    if (response.status === 401) {
      unauthorizedHandler?.()
    }
    throw apiError
  }
  return payload as T
}

async function loadCsrf(): Promise<CsrfToken> {
  if (csrfToken) {
    return csrfToken
  }
  const generation = csrfGeneration
  if (!csrfRequest) {
    csrfRequest = fetchCsrf()
      .then((token) => {
        if (generation === csrfGeneration) {
          csrfToken = token
        }
        return token
      })
      .finally(() => {
        if (generation === csrfGeneration) {
          csrfRequest = null
        }
      })
  }
  const token = await csrfRequest
  if (generation !== csrfGeneration || csrfToken === null) {
    return loadCsrf()
  }
  return token
}

async function fetchCsrf(): Promise<CsrfToken> {
  const payload = await request<unknown>(CSRF_PATH)
  if (!isRecord(payload)) {
    throw new ApiError(200, 'CSRF token response was incomplete')
  }
  const headerName =
    typeof payload.headerName === 'string' && payload.headerName.length > 0
      ? payload.headerName
      : DEFAULT_CSRF_HEADER
  const token = readCsrfCookie()
  if (!token) {
    throw new ApiError(200, 'CSRF token response was incomplete')
  }
  return { headerName, token }
}

function readCsrfCookie(): string | null {
  if (typeof document === 'undefined') {
    return null
  }
  const cookies = document.cookie ? document.cookie.split('; ') : []
  for (const cookie of cookies) {
    const separator = cookie.indexOf('=')
    if (separator === -1) {
      continue
    }
    if (cookie.slice(0, separator) !== CSRF_COOKIE) {
      continue
    }
    const value = cookie.slice(separator + 1)
    try {
      return decodeURIComponent(value)
    } catch {
      return value
    }
  }
  return null
}

function resetCsrf(): void {
  csrfGeneration += 1
  csrfToken = null
  csrfRequest = null
}

function resolveUrl(path: string): string {
  return new URL(path, apiBaseUrl()).toString()
}

function apiBaseUrl(): string {
  const configured = import.meta.env.VITE_API_BASE_URL
  if (typeof configured === 'string' && configured.trim() !== '') {
    return configured.trim().replace(/\/$/, '')
  }
  return DEFAULT_API_BASE_URL
}

async function readPayload(response: Response): Promise<unknown> {
  const text = await response.text()
  if (text.trim() === '') {
    return undefined
  }
  try {
    return JSON.parse(text) as unknown
  } catch {
    if (!response.ok) {
      throw new ApiError(response.status, `Request failed (${response.status})`)
    }
    throw new ApiError(response.status, 'Response was not valid JSON')
  }
}

function toApiError(status: number, payload: unknown): ApiError {
  if (!isRecord(payload)) {
    return new ApiError(status, `Request failed (${status})`)
  }
  const message = typeof payload.message === 'string' ? payload.message : `Request failed (${status})`
  const error = typeof payload.error === 'string' ? payload.error : undefined
  const details = Array.isArray(payload.details)
    ? payload.details.filter((item): item is string => typeof item === 'string')
    : undefined
  return new ApiError(status, message, error, details)
}

function parseSessionUser(payload: unknown): SessionUser {
  if (!isSessionUser(payload)) {
    throw new ApiError(200, 'Account response was incomplete')
  }
  return payload
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}
