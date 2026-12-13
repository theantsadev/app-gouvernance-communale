package com.commune.app.signalement.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.service.RegleEnregistrementDescente;
import org.springframework.stereotype.Component;

// Métier : règles d'enregistrement d'une descente rattachée à un signalement.
@Component
public class RegleEnregistrementDescenteSignalement implements RegleEnregistrementDescente {

    private final SignalementRepository signalementRepository;

    public RegleEnregistrementDescenteSignalement(SignalementRepository signalementRepository) {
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
        if (!Statuts.Signalement.ORDRE_MISSION_VISE.idStatut().equals(signalement.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "Le signalement doit être en « Ordre de mission visé » pour enregistrer une descente.");
        }
    }
}
