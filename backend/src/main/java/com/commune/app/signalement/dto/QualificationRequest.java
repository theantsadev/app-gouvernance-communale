package com.commune.app.signalement.dto;

import com.commune.app.commun.AuthException;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

// Métier : données saisies pour qualifier un signalement.
public record QualificationRequest(String idTypeSignalement, String idUrgence, Set<String> idRisques) {

    // Métier : contrôle unitaire des champs.
    public void valider() {
        if (idTypeSignalement == null || idTypeSignalement.isBlank()) {
            throw AuthException.formulaire("Le type de signalement est obligatoire.", "idTypeSignalement");
        }
        if (idUrgence == null || idUrgence.isBlank()) {
            throw AuthException.formulaire("L'urgence est obligatoire.", "idUrgence");
        }
    }

    // Métier : retire les espaces, les identifiants vides et les doublons (à appeler après valider).
    public QualificationRequest normalisee() {
        Set<String> risques = idRisques == null
                ? Set.of()
                : idRisques.stream()
                        .filter(Objects::nonNull)
                        .map(String::trim)
                        .filter(id -> !id.isEmpty())
                        .collect(Collectors.toCollection(LinkedHashSet::new));
        return new QualificationRequest(idTypeSignalement.trim(), idUrgence.trim(), risques);
    }
}