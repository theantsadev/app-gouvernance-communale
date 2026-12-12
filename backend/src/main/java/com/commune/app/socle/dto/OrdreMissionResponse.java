package com.commune.app.socle.dto;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.OrdreMission;
import com.commune.app.socle.entity.Statut;

// Métier : ordre de mission retourné par l'API.
public record OrdreMissionResponse(
        String idOrdreMission,
        String idIntervention,
        String destination,
        String motif,
        String moyenTransport,
        LocalDate dateEmission,
        String idStatut,
        String libelleStatut,
        String idChefService,
        List<AgentResponse> agents) {

    public static OrdreMissionResponse fromEntity(OrdreMission ordre, Statut statut, List<Agent> agents) {
        return new OrdreMissionResponse(
                ordre.getIdOrdreMission(),
                ordre.getIdIntervention(),
                ordre.getDestination(),
                ordre.getMotif(),
                ordre.getMoyenTransport(),
                ordre.getDateEmission(),
                ordre.getIdStatut(),
                statut.getLibelle(),
                ordre.getIdChefService(),
                agents.stream()
                        .sorted(Comparator.comparing(Agent::getNom))
                        .map(AgentResponse::fromEntity)
                        .toList());
    }
}
