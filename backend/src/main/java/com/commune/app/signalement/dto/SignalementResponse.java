package com.commune.app.signalement.dto;

import com.commune.app.commun.PointGeographique;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.socle.entity.Personne;
import com.commune.app.socle.entity.Statut;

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
        String libelleStatut,
        boolean modifiable,
        String idFkt,
        String libelleFkt,
        String idService,
        String libelleService,
        String idCanal,
        String libelleCanal,
        String idTypeSignalement,
        String libelleTypeSignalement,
        String idUrgence,
        String libelleUrgence,
        List<String> idRisques,
        List<String> libellesRisques,
        PointGeographique point,
        String idUtilisateur,
        List<PersonneResponse> demandeurs) {

    public static SignalementResponse fromEntity(
            Signalement signalement,
            Statut statut,
            LibellesSignalement libelles,
            PointGeographique point,
            List<Personne> demandeurs) {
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
                statut.getLibelle(),
                statut.isModifiable(),
                signalement.getIdFkt(),
                libelles.fkt(),
                signalement.getIdService(),
                libelles.service(),
                signalement.getIdCanal(),
                libelles.canal(),
                signalement.getIdTypeSignalement(),
                libelles.typeSignalement(),
                signalement.getIdUrgence(),
                libelles.urgence(),
                signalement.getIdRisques().stream().sorted().toList(),
                libelles.risques(),
                point,
                signalement.getIdUtilisateur(),
                demandeurs.stream().map(PersonneResponse::fromEntity).toList());
    }
}
