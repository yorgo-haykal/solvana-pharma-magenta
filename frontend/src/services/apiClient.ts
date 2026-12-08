const API_BASE_URL = '/api/v1'
const CSRF_HEADER = 'X-XSRF-TOKEN'
const METHODS_NEEDING_CSRF = ['POST', 'PUT', 'PATCH', 'DELETE']

export interface FieldViolation {
  field: string
  message: string
}

export interface ProblemDetail {
  type?: string
  title: string
  status: number
  detail?: string
  instance?: string
  violations?: FieldViolation[]
}

export class ApiError extends Error {
  readonly status: number
  readonly problem: ProblemDetail | null

  constructor(status: number, problem: ProblemDetail | null) {
    super(problem?.detail ?? problem?.title ?? `Request failed with status ${status}`)
    this.name = 'ApiError'
    this.status = status
    this.problem = problem
  }
}

let csrfToken: string | null = null
let unauthorizedHandler: (() => void) | null = null

export function setCsrfToken(token: string | null) {
  csrfToken = token
}

export function setUnauthorizedHandler(handler: (() => void) | null) {
  unauthorizedHandler = handler
}

async function request<T>(path: string, method = 'GET', data?: unknown): Promise<T> {
  const headers = new Headers()

  if (data !== undefined) {
    headers.set('Content-Type', 'application/json')
  }
  if (csrfToken && METHODS_NEEDING_CSRF.includes(method)) {
    headers.set(CSRF_HEADER, csrfToken)
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method,
    headers,
    credentials: 'include',
    body: data === undefined ? undefined : JSON.stringify(data),
  })

  if (!response.ok) {
    if (response.status === 401 && !path.startsWith('/auth/')) {
      unauthorizedHandler?.()
    }
    const problem = await response.json().catch(() => null)
    throw new ApiError(response.status, problem)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json() as Promise<T>
}

export const apiClient = {
  get: <T>(path: string) => request<T>(path),
  post: <T>(path: string, data?: unknown) => request<T>(path, 'POST', data),
  put: <T>(path: string, data?: unknown) => request<T>(path, 'PUT', data),
  patch: <T>(path: string, data?: unknown) => request<T>(path, 'PATCH', data),
  delete: <T>(path: string) => request<T>(path, 'DELETE'),
}
