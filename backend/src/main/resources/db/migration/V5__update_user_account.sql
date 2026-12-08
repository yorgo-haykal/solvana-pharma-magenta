ALTER TABLE user_account ADD COLUMN id_business_partner BIGINT REFERENCES business_partner (id_business_partner);
ALTER TABLE user_account ADD COLUMN id_region BIGINT REFERENCES region (id_region);
ALTER TABLE user_account DROP COLUMN IF EXISTS id_supplier;
ALTER TABLE user_account ALTER COLUMN id_site SET DATA TYPE BIGINT;
ALTER TABLE user_account ADD CONSTRAINT fk_user_site FOREIGN KEY (id_site) REFERENCES site (id_site);