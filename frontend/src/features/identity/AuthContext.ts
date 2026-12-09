import { createContext } from 'react'
import type { LoginRequest, User } from '../../types/auth'

export type AuthStatus = 'loading' | 'authenticated' | 'anonymous'

export interface AuthContextValue {
  user: User | null
  status: AuthStatus
  sessionExpired: boolean
  login(credentials: LoginRequest): Promise<void>
  logout(): Promise<void>
}

export const AuthContext = createContext<AuthContextValue | null>(null)
