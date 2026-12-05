package com.commune.app.signalement.dto;

import java.util.List;

// Métier : libellés des référentiels d'un signalement, pour l'affichage de la fiche.
public record LibellesSignalement(
        String fkt,
        String service,
        String canal,
        String typeSignalement,
        String urgence,
        List<String> risques) {
}
