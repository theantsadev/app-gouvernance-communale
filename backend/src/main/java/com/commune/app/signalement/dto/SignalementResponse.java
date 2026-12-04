package com.commune.app.signalement.dto;

import com.commune.app.signalement.entity.Signalement;
import com.commune.app.socle.entity.Personne;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SignalementResponse(
        String idSignalement,
        String objet,
        String description,
        String quartier,
        String lot,
        LocalDate dateLettre,
        LocalDate dateReception,
        LocalDateTime dateCreation,
        LocalDateTime dateModification,
        String idStatut,
        String idFkt,
        String idService,
        String idCanal,
        String idUtilisateur,
        List<PersonneResponse> demandeurs) {

    public static SignalementResponse fromEntity(Signalement signalement, List<Personne> demandeurs) {
        return new SignalementResponse(
                signalement.getIdSignalement(),
                signalement.getObjet(),
                signalement.getDescription(),
                signalement.getQuartier(),
                signalement.getLot(),
                signalement.getDateLettre(),
                signalement.getDateReception(),
                signalement.getDateCreation(),
                signalement.getDateModification(),
                signalement.getIdStatut(),
                signalement.getIdFkt(),
                signalement.getIdService(),
                signalement.getIdCanal(),
                signalement.getIdUtilisateur(),
                demandeurs.stream().map(PersonneResponse::fromEntity).toList());
    }
}
