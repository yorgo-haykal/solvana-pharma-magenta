ALTER TABLE user_account ADD COLUMN id_business_partner INTEGER;
ALTER TABLE user_account ADD COLUMN id_region INTEGER;
ALTER TABLE user_account DROP COLUMN IF EXISTS id_supplier;