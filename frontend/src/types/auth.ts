export type Role = 'ADMIN' | 'REGIONAL_PLANNER' | 'PHARMACIST' | 'QUALITY' | 'EXTERNAL_PARTNER'

export type UserStatus = 'PENDING' | 'ACTIVE' | 'INACTIVE'

export interface User {
    id: number
    firstName: string
    lastName: string
    email: string
    phone?: string | null
    role: Role
    status: UserStatus
    regionId?: number | null
    siteId?: number | null
    businessPartnerId?: number | null
}

export interface LoginRequest {
    email: string
    password: string
}

export interface CsrfToken {
    headerName: string
    token: string
}