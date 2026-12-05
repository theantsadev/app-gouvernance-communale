-- Base : données de test des référentiels de signalement.
BEGIN;

INSERT INTO TYPE_SIGNALEMENT (id_type_signalement, libelle, libelle_mg, id_service) VALUES
   ('EHA-FUITE',       'Fuite d''eau',                   NULL, 'EHA'),
   ('EHA-ASSAIN',      'Problème d''assainissement',     NULL, 'EHA'),
   ('ST-VOIRIE',       'Dégradation de voirie',          NULL, 'ST'),
   ('ST-ECLAIRAGE',    'Eclairage public',               NULL, 'ST')
ON CONFLICT DO NOTHING;

INSERT INTO URGENCE (id_urgence, niveau, libelle, libelle_mg) VALUES
   ('URG-1', 1, 'Faible',  NULL),
   ('URG-2', 2, 'Moderee', NULL),
   ('URG-3', 3, 'Elevee',  NULL)
ON CONFLICT DO NOTHING;

INSERT INTO RISQUE (id_risque, libelle, libelle_mg) VALUES
   ('RIS-INONDATION',  'Inondation',         NULL),
   ('RIS-ACCIDENT',    'Risque d''accident', NULL),
   ('RIS-INSALUBRITE', 'Insalubrite',        NULL),
   ('RIS-POLLUTION',   'Pollution',          NULL)
ON CONFLICT DO NOTHING;

COMMIT;
