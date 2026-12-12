package com.commune.app.commun;

import java.util.Arrays;

// Métier : types de décision. Chacun porte un seul type d'objet. Un nouveau type = une ligne ici + une classe RegleDecision.
public enum TypeDecision {
    DECISION_DEVIS_MAIRE(TypeObjet.DEVIS),
    DECISION_DEVIS_FINANCE(TypeObjet.DEVIS),
    DECISION_ORDRE_MISSION_MAIRE(TypeObjet.ORDRE_MISSION);

    private final TypeObjet typeObjet;

    TypeDecision(TypeObjet typeObjet) {
        this.typeObjet = typeObjet;
    }

    public TypeObjet typeObjet() {
        return typeObjet;
    }

    public static TypeDecision depuis(String code) {
        return Arrays.stream(values())
                .filter(type -> type.name().equals(code))
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire("Type de décision inconnu.", "typeDecision"));
    }
}
