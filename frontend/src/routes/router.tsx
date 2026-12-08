import { createBrowserRouter } from 'react-router'
import AppLayout from '../layouts/AppLayout'
import ComingSoon from '../components/ComingSoon'
import LoginPage from '../features/identity/LoginPage'

export const router = createBrowserRouter([
  {
    path: '/login',
    element: <LoginPage />,
  },
  {
    path: '/',
    element: <AppLayout />,
    children: [
      { index: true, element: <ComingSoon title="Dashboard" /> },
      { path: 'inventory', element: <ComingSoon title="Stocks" /> },
      { path: 'orders', element: <ComingSoon title="Commandes" /> },
      { path: 'shipments', element: <ComingSoon title="Expéditions" /> },
      { path: 'quality', element: <ComingSoon title="Qualité" /> },
      { path: 'masterdata', element: <ComingSoon title="Référentiels" /> },
      { path: 'users', element: <ComingSoon title="Utilisateurs" /> },
      { path: '*', element: <ComingSoon title="Page introuvable" /> },
    ],
  },
])
