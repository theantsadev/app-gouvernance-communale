package com.commune.app.socle.dto;

import com.commune.app.commun.PointGeographique;
import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Descente;
import java.util.Comparator;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// Métier : réponse de l'enregistrement d'une descente.
public record DescenteResponse(
        String idDescente,
        String type,
        String localite,
        LocalDate dateDescente,
        LocalTime heureArrivee,
        LocalTime heureDepart,
        String observations,
        String idOrdreMission,
        String idIntervention,
        List<AgentResponse> agents,
        PointGeographique point) {

    public static DescenteResponse fromEntity(
            Descente descente,
            String idIntervention,
            PointGeographique point,
            List<Agent> agents) {
        return new DescenteResponse(
                descente.getIdDescente(),
                descente.getType(),
                descente.getLocalite(),
                descente.getDateDescente(),
                descente.getHeureArrivee(),
                descente.getHeureDepart(),
                descente.getObservations(),
                descente.getIdOrdreMission(),
                idIntervention,
                agents.stream()
                        .sorted(Comparator.comparing(Agent::getNom).thenComparing(Agent::getPrenom))
                        .map(AgentResponse::fromEntity)
                        .toList(),
                point);
    }
}
