package com.commune.app.commun;

// Métier : codes des statuts par type d'objet, alignés sur la table STATUT.
// Le libellé et le caractère modifiable restent dans la base (source unique).
public final class Statuts {

    private Statuts() {
    }

    // Métier : contrat commun, l'identifiant d'un statut est type_objet + '_' +
    // code.
    public interface Constante {
        String typeObjet();

        int code();

        default String idStatut() {
            return typeObjet() + "_" + code();
        }
    }

    public enum Signalement implements Constante {
        RECU(10),
        QUALIFIE(20),
        DEVIS_EN_VALIDATION(30),
        DEPENSE_AUTORISEE(40),
        INTERVENTION_PLANIFIEE(50),
        ORDRE_MISSION_VISE(60),
        INTERVENTION_REALISEE(70),
        CLOTURE(80),
        EN_ATTENTE(90),
        ANNULE(99);

        private final int code;

        Signalement(int code) {
            this.code = code;
        }

        @Override
        public String typeObjet() {
            return "SIGNALEMENT";
        }

        @Override
        public int code() {
            return code;
        }
    }

    public enum Devis implements Constante {
        BROUILLON(10),
        SOUMIS_AU_MAIRE(20),
        VALIDE(30),
        REFUSE(40);

        private final int code;

        Devis(int code) {
            this.code = code;
        }

        @Override
        public String typeObjet() {
            return "DEVIS";
        }

        @Override
        public int code() {
            return code;
        }
    }

    public enum OrdreMission implements Constante {
        ETABLI(10),
        VISE(20),
        REFUSE(30),
        ANNULE(99);

        private final int code;

        OrdreMission(int code) {
            this.code = code;
        }

        @Override
        public String typeObjet() {
            return "ORDRE_MISSION";
        }

        @Override
        public int code() {
            return code;
        }
    }

    public enum Intervention implements Constante {
        PLANIFIEE(10),
        EN_COURS(20),
        REALISEE(30),
        CLOTUREE(40),
        ANNULEE(99);

        private final int code;

        Intervention(int code) {
            this.code = code;
        }

        @Override
        public String typeObjet() {
            return "INTERVENTION";
        }

        @Override
        public int code() {
            return code;
        }
    }

    public enum Plainte implements Constante {
        OUVERTE(10),
        CONVOCATION_EMISE(20),
        REUNION_TENUE(30),
        RESOLU(40),
        NON_RESOLU(50),
        ANNULEE(99);

        private final int code;

        Plainte(int code) {
            this.code = code;
        }

        @Override
        public String typeObjet() {
            return "PLAINTE";
        }

        @Override
        public int code() {
            return code;
        }
    }

    public enum DossierPermis implements Constante {
        DEPOSE(10),
        EN_TRAITEMENT(20),
        COMPLET(30),
        PERMIS_DELIVRE(40),
        REFUSE(50),
        ANNULE(99);

        private final int code;

        DossierPermis(int code) {
            this.code = code;
        }

        @Override
        public String typeObjet() {
            return "DOSSIER_PERMIS";
        }

        @Override
        public int code() {
            return code;
        }
    }

    public enum CertificatNc implements Constante {
        EMIS(10),
        SIGNE(20),
        ANNULE(99);

        private final int code;

        CertificatNc(int code) {
            this.code = code;
        }

        @Override
        public String typeObjet() {
            return "CERTIFICAT_NC";
        }

        @Override
        public int code() {
            return code;
        }
    }

    public enum Sanction implements Constante {
        A_PAYER(10),
        PAYEE(20),
        ANNULEE(99);

        private final int code;

        Sanction(int code) {
            this.code = code;
        }

        @Override
        public String typeObjet() {
            return "SANCTION";
        }

        @Override
        public int code() {
            return code;
        }
    }
}