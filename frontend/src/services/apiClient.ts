const API_BASE_URL = '/api/v1'

export interface ApiErrorBody {
    code?: string
    message?: string
    fieldErrors?: Record<string, string>
    traceId?: string
}

export class ApiError extends Error {
    readonly status: number
    readonly body: ApiErrorBody | null

    constructor(status: number, body: ApiErrorBody | null) {
        super(body?.message ?? `Request failed with status ${status}`)
        this.name = 'ApiError'
        this.status = status
        this.body = body
    }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
    const response = await fetch(`${API_BASE_URL}${path}`, {
        ...options,
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            ...options.headers,
        },
    })

    if (!response.ok) {
        const body = await response.json().catch(() => null)
        throw new ApiError(response.status, body)
    }

    if (response.status === 204) {
        return undefined as T
    }

    return response.json() as Promise<T>
}

export const apiClient = {
    get: <T>(path: string) => request<T>(path),
    post: <T>(path: string, data?: unknown) =>
        request<T>(path, { method: 'POST', body: JSON.stringify(data) }),
    patch: <T>(path: string, data?: unknown) =>
        request<T>(path, { method: 'PATCH', body: JSON.stringify(data) }),
    delete: <T>(path: string) => request<T>(path, { method: 'DELETE' }),
}