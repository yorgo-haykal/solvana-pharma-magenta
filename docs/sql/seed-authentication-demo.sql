-- Solvana Pharma - Authentication demo data
-- For local development and manual API testing only.
-- Run after Flyway has initialized the database.
-- Never execute this script in production.

BEGIN;

CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO user_account (
    first_name,
    last_name,
    email,
    password,
    user_role,
    status,
    creation_date
)
VALUES
    (
        'System',
        'Administrator',
        'admin@solvana.example',
        crypt('SolvanaAdmin2026!', gen_salt('bf', 10)),
        'ADMIN',
        'ACTIVE',
        CURRENT_TIMESTAMP
    ),
    (
        'Inactive',
        'User',
        'inactive@solvana.example',
        crypt('SolvanaTest2026!', gen_salt('bf', 10)),
        'QUALITY',
        'INACTIVE',
        CURRENT_TIMESTAMP
    ),
    (
        'Pending',
        'User',
        'pending@solvana.example',
        crypt('SolvanaTest2026!', gen_salt('bf', 10)),
        'QUALITY',
        'PENDING',
        CURRENT_TIMESTAMP
    )
    ON CONFLICT (email) DO NOTHING;

COMMIT;

-- Verify demo accounts without exposing password hashes.

SELECT
    id_user,
    first_name,
    last_name,
    email,
    user_role,
    status,
    creation_date
FROM user_account
WHERE email IN (
                'admin@solvana.example',
                'inactive@solvana.example',
                'pending@solvana.example'
    )
ORDER BY id_user;