package com.commune.app.commun;

import java.util.Arrays;

// Métier : résultat d'une décision.
public enum ResultatDecision {
    FAVORABLE,
    DEFAVORABLE;

    public static ResultatDecision depuis(String code) {
        return Arrays.stream(values())
                .filter(resultat -> resultat.name().equals(code))
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire(
                        "Le résultat est obligatoire : favorable ou défavorable.",
                        "resultat"));
    }
}
