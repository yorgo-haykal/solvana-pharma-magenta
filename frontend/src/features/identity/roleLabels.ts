import type { Role } from '../../types/auth'

export const ROLE_LABELS: Record<Role, string> = {
  ADMIN: 'Administrator',
  REGIONAL_PLANNER: 'Regional Planner',
  PHARMACIST: 'Pharmacist',
  QUALITY: 'Quality / Regulatory',
  EXTERNAL_PARTNER: 'External Partner',
}
