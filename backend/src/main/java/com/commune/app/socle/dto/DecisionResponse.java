package com.commune.app.socle.dto;

import com.commune.app.socle.entity.Decision;

import java.time.LocalDateTime;

// Métier : décision retournée par l'API.
public record DecisionResponse(
        String idDecision,
        String typeDecision,
        String typeObjet,
        String idObjet,
        String resultat,
        String motif,
        String decideurNom,
        LocalDateTime dateDecision,
        String mode,
        String idEnregistrePar) {

    public static DecisionResponse fromEntity(Decision decision) {
        return new DecisionResponse(
                decision.getIdDecision(),
                decision.getTypeDecision(),
                decision.getTypeObjet(),
                decision.getIdObjet(),
                decision.getResultat(),
                decision.getMotif(),
                decision.getDecideurNom(),
                decision.getDateDecision(),
                decision.getMode(),
                decision.getIdEnregistrePar());
    }
}
