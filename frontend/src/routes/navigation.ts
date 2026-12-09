import type { Role } from '../types/auth'

const ALL_ROLES: Role[] = ['ADMIN', 'REGIONAL_PLANNER', 'PHARMACIST', 'QUALITY', 'EXTERNAL_PARTNER']

export const ROUTE_ROLES = {
  home: ALL_ROLES,
  dashboard: ['ADMIN', 'REGIONAL_PLANNER'],
  inventory: ['ADMIN', 'REGIONAL_PLANNER', 'PHARMACIST'],
  orders: ['ADMIN', 'REGIONAL_PLANNER', 'PHARMACIST', 'EXTERNAL_PARTNER'],
  shipments: ['ADMIN', 'REGIONAL_PLANNER', 'PHARMACIST', 'EXTERNAL_PARTNER'],
  quality: ['ADMIN', 'QUALITY'],
  masterdata: ['ADMIN'],
  users: ['ADMIN'],
} satisfies Record<string, Role[]>

export interface NavItem {
  to: string
  label: string
  roles: Role[]
}

export const navItems: NavItem[] = [
  { to: '/', label: 'Home', roles: ROUTE_ROLES.home },
  { to: '/dashboard', label: 'Dashboard', roles: ROUTE_ROLES.dashboard },
  { to: '/inventory', label: 'Stocks', roles: ROUTE_ROLES.inventory },
  { to: '/orders', label: 'Orders', roles: ROUTE_ROLES.orders },
  { to: '/shipments', label: 'Shipments', roles: ROUTE_ROLES.shipments },
  { to: '/quality', label: 'Quality', roles: ROUTE_ROLES.quality },
  { to: '/masterdata', label: 'Master Data', roles: ROUTE_ROLES.masterdata },
  { to: '/users', label: 'Users', roles: ROUTE_ROLES.users },
]
