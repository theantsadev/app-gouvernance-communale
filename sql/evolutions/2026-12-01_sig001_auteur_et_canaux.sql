-- Evolution SIG-001 : conserve l'auteur du signalement et complète les canaux.

ALTER TABLE SIGNALEMENT
    ADD COLUMN IF NOT EXISTS id_utilisateur VARCHAR(20);

UPDATE SIGNALEMENT s
SET id_utilisateur = (
    SELECT h.id_utilisateur
    FROM HISTORIQUE_ACTION h
    WHERE h.type_objet = 'SIGNALEMENT'
      AND h.id_objet = s.id_signalement
    ORDER BY h.date_action, h.id_action
    LIMIT 1
)
WHERE s.id_utilisateur IS NULL;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM SIGNALEMENT WHERE id_utilisateur IS NULL) THEN
        RAISE EXCEPTION
            'SIG-001 : attribuez un utilisateur aux anciens signalements sans historique avant cette evolution.';
    END IF;
END;
$$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'fk_signalement_utilisateur'
          AND conrelid = 'signalement'::regclass
    ) THEN
        ALTER TABLE SIGNALEMENT
            ADD CONSTRAINT fk_signalement_utilisateur
            FOREIGN KEY (id_utilisateur) REFERENCES UTILISATEUR(id_utilisateur);
    END IF;
END;
$$;

ALTER TABLE SIGNALEMENT
    ALTER COLUMN id_utilisateur SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_signalement_auteur
    ON SIGNALEMENT (id_utilisateur);

INSERT INTO CANAL (id_canal, libelle) VALUES
    ('APPEL', 'Appel'),
    ('CONSTAT', 'Constat')
ON CONFLICT (id_canal) DO NOTHING;
