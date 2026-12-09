import { ApiError } from '../../services/apiClient'
import type { LoginRequest, User } from '../../types/auth'
import type { AuthApi } from './authApi'

const MOCK_PASSWORD = 'Password123!'

const mockUsers: User[] = [
  {
    id: 1,
    firstName: 'Alice',
    lastName: 'Admin',
    email: 'admin@solvana.test',
    role: 'ADMIN',
    status: 'ACTIVE',
  },
  {
    id: 2,
    firstName: 'Paul',
    lastName: 'Planner',
    email: 'planner@solvana.test',
    role: 'REGIONAL_PLANNER',
    status: 'ACTIVE',
    regionId: 1,
  },
  {
    id: 3,
    firstName: 'Sarah',
    lastName: 'Pharma',
    email: 'pharmacist@solvana.test',
    role: 'PHARMACIST',
    status: 'ACTIVE',
    siteId: 1,
  },
  {
    id: 4,
    firstName: 'Quentin',
    lastName: 'Quality',
    email: 'quality@solvana.test',
    role: 'QUALITY',
    status: 'ACTIVE',
  },
  {
    id: 5,
    firstName: 'Pierre',
    lastName: 'Partner',
    email: 'partner@solvana.test',
    role: 'EXTERNAL_PARTNER',
    status: 'ACTIVE',
    businessPartnerId: 1,
  },
  {
    id: 6,
    firstName: 'Nina',
    lastName: 'Pending',
    email: 'pending@solvana.test',
    role: 'PHARMACIST',
    status: 'PENDING',
    siteId: 1,
  },
]

let currentUser: User | null = null

const delay = () => new Promise((resolve) => setTimeout(resolve, 300))

export const mockAuthApi: AuthApi = {
  async fetchCsrfToken() {
    await delay()
  },

  async login({ email, password }: LoginRequest) {
    await delay()
    const user = mockUsers.find((u) => u.email === email)

    if (!user || password !== MOCK_PASSWORD) {
      throw new ApiError(401, {
        status: 401,
        title: 'Unauthorized',
        detail: 'Invalid email or password',
      })
    }
    if (user.status !== 'ACTIVE') {
      throw new ApiError(403, { status: 403, title: 'Forbidden', detail: 'Account is not active' })
    }

    currentUser = user
    return user
  },

  async logout() {
    await delay()
    currentUser = null
  },

  async getCurrentUser() {
    await delay()
    if (!currentUser) {
      throw new ApiError(401, { status: 401, title: 'Unauthorized', detail: 'Not authenticated' })
    }
    return currentUser
  },
}
