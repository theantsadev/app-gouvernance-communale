package com.commune.app.commun;

import java.util.Arrays;

// Métier : mode d'enregistrement d'un visa ou d'une décision (papier ou électronique).
public enum ModeSaisie {
    PAPIER,
    ELECTRONIQUE;

    public static ModeSaisie depuis(String code) {
        return Arrays.stream(values())
                .filter(mode -> mode.name().equals(code))
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire(
                        "Le mode est obligatoire : papier ou électronique.",
                        "mode"));
    }
}