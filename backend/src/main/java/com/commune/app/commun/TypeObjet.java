package com.commune.app.commun;

import java.util.Arrays;

// Métier : objets sur lesquels on peut joindre des fichiers (nom = valeur de type_objet en base).
public enum TypeObjet {
    SIGNALEMENT("SIGNALEMENT", "id_signalement"),
    DEVIS("DEVIS", "id_devis"),
    ORDRE_MISSION("ORDRE_MISSION", "id_ordre_mission"),
    INTERVENTION("INTERVENTION", "id_intervention"),
    DESCENTE("DESCENTE", "id_descente"),
    PLAINTE("PLAINTE", "id_plainte"),
    DOSSIER_PERMIS("DOSSIER_PERMIS", "id_dossier_permis"),
    CERTIFICAT_NC("CERTIFICAT_NON_CONFORMITE", "id_certificat_non_conformite"),
    SANCTION("SANCTION", "id_sanction"),
    VISA("VISA", "id_visa"),
    DECISION("DECISION", "id_decision");

    private final String table;
    private final String colonneId;

    TypeObjet(String table, String colonneId) {
        this.table = table;
        this.colonneId = colonneId;
    }

    public String table() {
        return table;
    }

    public String colonneId() {
        return colonneId;
    }

    // Métier : retrouve le type à partir de son code, sinon erreur de formulaire.
    public static TypeObjet depuis(String code) {
        return Arrays.stream(values())
                .filter(type -> type.name().equals(code))
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire("Type d'objet inconnu.", "typeObjet"));
    }
}