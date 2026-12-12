package com.commune.app.signalement.dto;

import com.commune.app.commun.PointGeographique;
import com.commune.app.signalement.entity.Descente;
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
        PointGeographique point,
        String idOrdreMission,
        List<String> idAgents) {

    public static DescenteResponse fromEntity(Descente descente, PointGeographique point) {
        return new DescenteResponse(
                descente.getIdDescente(),
                descente.getType(),
                descente.getLocalite(),
                descente.getDateDescente(),
                descente.getHeureArrivee(),
                descente.getHeureDepart(),
                descente.getObservations(),
                point,
                descente.getIdOrdreMission(),
                descente.getIdAgents().stream().sorted().toList());
    }
}
