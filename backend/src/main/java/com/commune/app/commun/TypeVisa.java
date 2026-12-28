package com.commune.app.commun;

import java.util.Arrays;

// Métier : types de visa. Chacun vise un seul type d'objet. Un nouveau visa = une ligne ici.
public enum TypeVisa {
    VISA_FKT(TypeObjet.SIGNALEMENT),
    VISA_FKT_DESCENTE(TypeObjet.DESCENTE),
    VISA_MAIRE_ORDRE_MISSION(TypeObjet.ORDRE_MISSION);

    private final TypeObjet typeObjet;

    TypeVisa(TypeObjet typeObjet) {
        this.typeObjet = typeObjet;
    }

    public TypeObjet typeObjet() {
        return typeObjet;
    }

    public static TypeVisa depuis(String code) {
        return Arrays.stream(values())
                .filter(type -> type.name().equals(code))
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire("Type de visa inconnu.", "typeVisa"));
    }
}