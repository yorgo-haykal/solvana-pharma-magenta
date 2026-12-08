import { createBrowserRouter } from 'react-router'
import AppLayout from '../layouts/AppLayout'
import ComingSoon from '../components/ComingSoon'
import LoginPage from '../features/identity/LoginPage'
import ProtectedRoute from '../features/identity/ProtectedRoute'
import { ROUTE_ROLES } from './navigation'

export const router = createBrowserRouter([
  { path: '/login', element: <LoginPage /> },
  {
    element: <ProtectedRoute />,
    children: [
      {
        path: '/',
        element: <AppLayout />,
        children: [
          { index: true, element: <ComingSoon title="Accueil" /> },
          {
            path: 'dashboard',
            element: (
              <ProtectedRoute allowedRoles={ROUTE_ROLES.dashboard}>
                <ComingSoon title="Dashboard" />
              </ProtectedRoute>
            ),
          },
          {
            path: 'inventory',
            element: (
              <ProtectedRoute allowedRoles={ROUTE_ROLES.inventory}>
                <ComingSoon title="Stocks" />
              </ProtectedRoute>
            ),
          },
          {
            path: 'orders',
            element: (
              <ProtectedRoute allowedRoles={ROUTE_ROLES.orders}>
                <ComingSoon title="Commandes" />
              </ProtectedRoute>
            ),
          },
          {
            path: 'shipments',
            element: (
              <ProtectedRoute allowedRoles={ROUTE_ROLES.shipments}>
                <ComingSoon title="Expéditions" />
              </ProtectedRoute>
            ),
          },
          {
            path: 'quality',
            element: (
              <ProtectedRoute allowedRoles={ROUTE_ROLES.quality}>
                <ComingSoon title="Qualité" />
              </ProtectedRoute>
            ),
          },
          {
            path: 'masterdata',
            element: (
              <ProtectedRoute allowedRoles={ROUTE_ROLES.masterdata}>
                <ComingSoon title="Référentiels" />
              </ProtectedRoute>
            ),
          },
          {
            path: 'users',
            element: (
              <ProtectedRoute allowedRoles={ROUTE_ROLES.users}>
                <ComingSoon title="Utilisateurs" />
              </ProtectedRoute>
            ),
          },
          { path: '*', element: <ComingSoon title="Page introuvable" /> },
        ],
      },
    ],
  },
])
