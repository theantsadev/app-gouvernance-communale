package com.commune.app.commun;

import java.util.Arrays;
import java.util.Locale;

// Métier : types de descente prévus par le workflow SIG-006.
public enum TypeDescente {
    MISSION,
    CONTROLE;

    public static TypeDescente depuis(String code) {
        String codeNormalise = code == null
                ? ""
                : code.trim().toUpperCase(Locale.ROOT).replace("Ô", "O");
        return Arrays.stream(values())
                .filter(type -> type.name().equals(codeNormalise))
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire(
                        "Le type de descente est obligatoire : mission ou contrôle.",
                        "type"));
    }
}
