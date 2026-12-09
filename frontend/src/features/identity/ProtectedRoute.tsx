import type { ReactNode } from 'react'
import { Navigate, Outlet, useLocation } from 'react-router'
import type { Role } from '../../types/auth'
import { useAuth } from './useAuth'

interface ProtectedRouteProps {
  allowedRoles?: Role[]
  children?: ReactNode
}

function ProtectedRoute({ allowedRoles, children }: ProtectedRouteProps) {
  const { status, user } = useAuth()
  const location = useLocation()

  if (status === 'loading') {
    return <p>Loading…</p>
  }

  if (!user) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return (
      <section>
        <h1>Access denied</h1>
        <p>You do not have permission to view this page.</p>
      </section>
    )
  }

  return children ?? <Outlet />
}

export default ProtectedRoute
