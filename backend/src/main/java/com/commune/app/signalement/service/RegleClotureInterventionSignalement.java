package com.commune.app.signalement.service;

import org.springframework.stereotype.Component;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import com.commune.app.socle.service.RegleClotureIntervention;

// Métier : clôture le signalement associé à une intervention réalisée.
@Component
public class RegleClotureInterventionSignalement implements RegleClotureIntervention {

    private final SignalementRepository signalementRepository;
    private final HistoriqueActionService historiqueActionService;

    public RegleClotureInterventionSignalement(
            SignalementRepository signalementRepository,
            HistoriqueActionService historiqueActionService) {
        this.signalementRepository = signalementRepository;
        this.historiqueActionService = historiqueActionService;
    }

    @Override
    public TypeObjet typeObjet() {
        return TypeObjet.SIGNALEMENT;
    }

    @Override
    public void cloturer(String idObjet, String idUtilisateur, String idServiceUtilisateur) {
        Signalement signalement = signalementRepository.findPourModification(idObjet)
                .orElseThrow(AuthException::signalementIntrouvable);

        if (idServiceUtilisateur != null && !idServiceUtilisateur.equals(signalement.getIdService())) {
            throw AuthException.permissionRefusee();
        }

        String statutAvant = signalement.getIdStatut();
        if (!Statuts.Signalement.INTERVENTION_REALISEE.idStatut().equals(statutAvant)) {
            throw AuthException.statutIncompatible(
                    "Le signalement doit être en « Intervention réalisée » pour clôturer l'intervention.");
        }

        String statutApres = Statuts.Signalement.CLOTURE.idStatut();
        signalement.changerStatut(statutApres, Temps.maintenant());
        signalementRepository.save(signalement);
        historiqueActionService.enregistrer(
                TypeObjet.SIGNALEMENT.name(),
                signalement.getIdSignalement(),
                "CLOTURER",
                null,
                idUtilisateur,
                statutAvant,
                statutApres);
    }
}
