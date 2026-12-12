package com.commune.app.signalement.service;

import org.springframework.stereotype.Component;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.service.RegleEtablissementOrdreMission;

// Métier : vérifie les conditions d'établissement d'un ordre de mission pour un signalement.
@Component
public class RegleEtablissementOrdreMissionSignalement implements RegleEtablissementOrdreMission {

    private final SignalementRepository signalementRepository;

    public RegleEtablissementOrdreMissionSignalement(SignalementRepository signalementRepository) {
        this.signalementRepository = signalementRepository;
    }

    @Override
    public TypeObjet typeObjet() {
        return TypeObjet.SIGNALEMENT;
    }

    @Override
    public void verifier(String idObjet, String idUtilisateur, String idServiceUtilisateur) {
        Signalement signalement = signalementRepository.findPourModification(idObjet)
                .orElseThrow(AuthException::signalementIntrouvable);

        if (idServiceUtilisateur != null && !idServiceUtilisateur.equals(signalement.getIdService())) {
            throw AuthException.permissionRefusee();
        }
        if (!Statuts.Signalement.INTERVENTION_PLANIFIEE.idStatut().equals(signalement.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "Le signalement doit être en « Intervention planifiée » pour établir un ordre de mission.");
        }
    }
}
