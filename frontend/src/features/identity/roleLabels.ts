import type { Role } from '../../types/auth'

export const ROLE_LABELS: Record<Role, string> = {
    ADMIN: 'Administrateur',
    REGIONAL_PLANNER: 'Planificateur régional',
    PHARMACIST: 'Pharmacien',
    QUALITY: 'Qualité / Réglementaire',
    EXTERNAL_PARTNER: 'Partenaire externe',
}