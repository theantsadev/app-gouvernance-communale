DELETE  FROM personne;


INSERT INTO personne (id_personne, nom, prenom, telephone, email, adresse, lot, type, id_fkt)
VALUES
    (generer_id('PER'), 'RAKOTO',  'Andry',  '0340000101', 'andry@example.test',  'Analamahitsy', 'A12', 'PERSONNE', NULL),
    (generer_id('PER'), 'RANDRIA', 'Miora',  '0340000102', 'miora@example.test',  'Ankadifotsy',  'B07', 'PERSONNE', NULL),
    (generer_id('PER'), 'RAZAFY',  'Hery',   '0340000103', 'hery@example.test',   'Ambohijatovo', 'C03', 'PERSONNE', NULL),
    (generer_id('PER'), 'RABE',    'Lalao',  '0340000104', 'lalao@example.test',  'Isotry',       'D21', 'PERSONNE', NULL),
    (generer_id('PER'), 'ANDRIAM', 'Fanja',  '0340000105', 'fanja@example.test',  'Anosy',        'E09', 'PERSONNE', NULL);
