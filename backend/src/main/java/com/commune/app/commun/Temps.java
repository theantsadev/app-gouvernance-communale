package com.commune.app.commun;

import java.time.LocalDateTime;
import java.time.ZoneId;

// Métier : l'heure officielle est celle de la commune, quel que soit le fuseau du serveur.
public final class Temps {

    public static final ZoneId FUSEAU = ZoneId.of("Indian/Antananarivo");

    private Temps() {
    }

    public static LocalDateTime maintenant() {
        return LocalDateTime.now(FUSEAU);
    }
}