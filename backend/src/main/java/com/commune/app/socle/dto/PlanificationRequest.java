package com.commune.app.socle.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * PlanificationRequest
 */
public record PlanificationRequest(String idObjet, String typeObjet, LocalDate datePrevue, List<String> agentIds) {

    public void valider() {
        if (idObjet == null || idObjet.isEmpty()) {
            throw new IllegalArgumentException("L'identifiant de l'objet est requis.");
        }
        if (typeObjet == null || typeObjet.isEmpty()) {
            throw new IllegalArgumentException("Le type de l'objet est requis.");
        }
        if (datePrevue == null) {
            throw new IllegalArgumentException("La date prévue est requise.");
        }
        if (agentIds == null || agentIds.isEmpty()) {
            throw new IllegalArgumentException("Les identifiants des agents sont requis.");
        }
    }

}
