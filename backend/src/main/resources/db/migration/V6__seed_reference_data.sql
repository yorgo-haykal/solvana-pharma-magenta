INSERT INTO region (name, country, code) VALUES
                                             ('Ile-de-France', 'France', 'IDF'),
                                             ('Auvergne-Rhone-Alpes', 'France', 'ARA'),
                                             ('Provence-Alpes-Cote d''Azur', 'France', 'PACA');

INSERT INTO site (site_type, name, address, city, post_code, id_region, capacity, cold_storage, client_type) VALUES
                                                                                                                 ('DISTRIBUTION_CENTER', 'Centre de distribution Paris Nord', '12 rue des Entrepots', 'Gennevilliers', '92230',
                                                                                                                  (SELECT id_region FROM region WHERE code = 'IDF'), 5000, TRUE, NULL),
                                                                                                                 ('DISTRIBUTION_CENTER', 'Centre de distribution Lyon Sud', '8 avenue du Rhone', 'Venissieux', '69200',
                                                                                                                  (SELECT id_region FROM region WHERE code = 'ARA'), 3000, FALSE, NULL),
                                                                                                                 ('CLIENT', 'Pharmacie Centrale Paris', '25 boulevard Voltaire', 'Paris', '75011',
                                                                                                                  (SELECT id_region FROM region WHERE code = 'IDF'), NULL, NULL, 'PHARMACY'),
                                                                                                                 ('CLIENT', 'Hopital Saint-Louis Lyon', '3 place de la Sante', 'Lyon', '69003',
                                                                                                                  (SELECT id_region FROM region WHERE code = 'ARA'), NULL, NULL, 'HOSPITAL'),
                                                                                                                 ('CLIENT', 'Pharmacie du Port Marseille', '14 quai du Port', 'Marseille', '13002',
                                                                                                                  (SELECT id_region FROM region WHERE code = 'PACA'), NULL, NULL, 'PHARMACY'),
                                                                                                                 ('CLIENT', 'Pharma en ligne Sud', '2 zone Eurosud', 'Aix-en-Provence', '13100',
                                                                                                                  (SELECT id_region FROM region WHERE code = 'PACA'), NULL, NULL, 'ONLINE');

INSERT INTO business_partner (name, official_code, country, partner_type) VALUES
                                                                              ('Laboratoires Alpha', 'FR-SUP-001', 'France', 'SUPPLIER'),
                                                                              ('TransMed Logistique', 'FR-CAR-001', 'France', 'CARRIER'),
                                                                              ('BioFret Europe', 'FR-BOT-001', 'France', 'BOTH');