import { render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router'
import { describe, expect, it, vi } from 'vitest'
import type { User } from '../../types/auth'
import { AuthContext, type AuthContextValue } from './AuthContext'
import ProtectedRoute from './ProtectedRoute'

const admin: User = {
    id: 1,
    firstName: 'Alice',
    lastName: 'Admin',
    email: 'admin@solvana.test',
    role: 'ADMIN',
    status: 'ACTIVE',
}

const pharmacist: User = {
    id: 3,
    firstName: 'Sarah',
    lastName: 'Pharma',
    email: 'pharmacist@solvana.test',
    role: 'PHARMACIST',
    status: 'ACTIVE',
    siteId: 1,
}

function renderUsersPage(auth: Partial<AuthContextValue>) {
    const value: AuthContextValue = {
        user: null,
        status: 'anonymous',
        sessionExpired: false,
        login: vi.fn(),
        logout: vi.fn(),
        ...auth,
    }

    render(
        <AuthContext.Provider value={value}>
            <MemoryRouter initialEntries={['/users']}>
                <Routes>
                    <Route path="/login" element={<p>Login page</p>} />
                    <Route
                        path="/users"
                        element={
                            <ProtectedRoute allowedRoles={['ADMIN']}>
                                <p>Users page</p>
                            </ProtectedRoute>
                        }
                    />
                </Routes>
            </MemoryRouter>
        </AuthContext.Provider>,
    )
}

describe('ProtectedRoute', () => {
    it('shows a loading message while the session is checked', () => {
        renderUsersPage({ status: 'loading' })
        expect(screen.getByText('Loading…')).toBeInTheDocument()
    })

    it('redirects to the login page when nobody is logged in', () => {
        renderUsersPage({})
        expect(screen.getByText('Login page')).toBeInTheDocument()
    })

    it('shows access denied when the role is not allowed', () => {
        renderUsersPage({ status: 'authenticated', user: pharmacist })
        expect(screen.getByText('Access denied')).toBeInTheDocument()
    })

    it('shows the page when the role is allowed', () => {
        renderUsersPage({ status: 'authenticated', user: admin })
        expect(screen.getByText('Users page')).toBeInTheDocument()
    })
})