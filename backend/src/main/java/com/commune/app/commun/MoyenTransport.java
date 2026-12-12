package com.commune.app.commun;

import java.util.Arrays;
import java.util.Locale;

public enum MoyenTransport {
    TERRE,
    VEHICULE;

    public static MoyenTransport depuis(String code) {
        String codeNormalise = code == null
                ? ""
                : code.trim().toUpperCase(Locale.ROOT).replace("É", "E");
        return Arrays.stream(values())
                .filter(moyen -> moyen.name().equals(codeNormalise))
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire(
                        "Le moyen de transport est obligatoire : terre ou véhicule.",
                        "moyenTransport"));
    }
}
