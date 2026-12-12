package com.commune.app.socle.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.entity.Statut;

// Métier : intervention retournée par l'API.
public record InterventionResponse(
        String idIntervention,
        String typeObjet,
        String idObjet,
        LocalDate datePrevue,
        String idStatut,
        String libelleStatut,
        String rapport,
        BigDecimal coutReel,
        LocalDate dateCloture,
        List<AgentResponse> agents) {

    public static InterventionResponse fromEntity(Intervention intervention, Statut statut) {
        return new InterventionResponse(
                intervention.getIdIntervention(),
                intervention.getTypeObjet(),
                intervention.getIdObjet(),
                intervention.getDatePrevue(),
                intervention.getIdStatut(),
                statut.getLibelle(),
                intervention.getRapport(),
                intervention.getCoutReel(),
                intervention.getDateCloture(),
                intervention.getAgents().stream()
                        .sorted(Comparator.comparing(Agent::getNom))
                        .map(AgentResponse::fromEntity)
                        .toList());
    }
}
