import { apiClient, setCsrfToken } from '../../services/apiClient'
import type { CsrfToken, LoginRequest, User } from '../../types/auth'
import { mockAuthApi } from './mockAuthApi'

export interface AuthApi {
    fetchCsrfToken(): Promise<void>
    login(credentials: LoginRequest): Promise<User>
    logout(): Promise<void>
    getCurrentUser(): Promise<User>
}

const realAuthApi: AuthApi = {
    async fetchCsrfToken() {
        const csrf = await apiClient.get<CsrfToken>('/auth/csrf')
        setCsrfToken(csrf.token)
    },

    async login(credentials) {
        const user = await apiClient.post<User>('/auth/login', credentials)
        await this.fetchCsrfToken()
        return user
    },

    async logout() {
        await apiClient.post<void>('/auth/logout')
        setCsrfToken(null)
    },

    getCurrentUser: () => apiClient.get<User>('/auth/me'),
}

const useMocks = import.meta.env.DEV && import.meta.env.VITE_USE_MOCKS !== 'false'

export const authApi: AuthApi = useMocks ? mockAuthApi : realAuthApi