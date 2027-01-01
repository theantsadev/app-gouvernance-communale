package com.commune.app.signalement.service;

import org.springframework.stereotype.Component;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeObjet;
import com.commune.app.commun.TypeVisa;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.entity.OrdreMission;
import com.commune.app.socle.repository.InterventionRepository;
import com.commune.app.socle.repository.OrdreMissionRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import com.commune.app.socle.service.RegleVisa;

// Métier : visa du maire sur un ordre de mission.
@Component
public class RegleVisaMaireOrdreMission implements RegleVisa {

    private final OrdreMissionRepository ordreMissionRepository;
    private final InterventionRepository interventionRepository;
    private final SignalementRepository signalementRepository;
    private final HistoriqueActionService historiqueActionService;

    public RegleVisaMaireOrdreMission(
            OrdreMissionRepository ordreMissionRepository,
            InterventionRepository interventionRepository,
            SignalementRepository signalementRepository,
            HistoriqueActionService historiqueActionService) {
        this.ordreMissionRepository = ordreMissionRepository;
        this.interventionRepository = interventionRepository;
        this.signalementRepository = signalementRepository;
        this.historiqueActionService = historiqueActionService;
    }

      @Override
    public TypeVisa typeVisa() {
        return TypeVisa.VISA_MAIRE_ORDRE_MISSION;
    }

    @Override
    public void verifier(String idObjet) {
    
    }



    @Override
    public void appliquer(String idObjet, String idUtilisateur) {
            OrdreMission ordreMission = ordreMissionRepository.findPourModification(idObjet)
                .orElseThrow(AuthException::ordreMissionIntrouvable);
        if (!Statuts.OrdreMission.ETABLI.idStatut().equals(ordreMission.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "L'ordre de mission n'est pas en attente du visa du maire.");
        }

        Intervention intervention = interventionRepository.findById(ordreMission.getIdIntervention())
                .orElseThrow(AuthException::interventionIntrouvable);
        if (!TypeObjet.SIGNALEMENT.name().equals(intervention.getTypeObjet())) {
            throw AuthException.formulaire("Ce type d'objet n'est pas encore pris en charge.", "typeObjet");
        }

        Signalement signalement = signalementRepository.findPourModification(intervention.getIdObjet())
                .orElseThrow(AuthException::signalementIntrouvable);
        if (!Statuts.Signalement.INTERVENTION_PLANIFIEE.idStatut().equals(signalement.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "Le signalement n'est pas en attente de l'ordre de mission visé.");
        }

        String statutOrdreAvant = ordreMission.getIdStatut();
        String statutOrdreApres = Statuts.OrdreMission.VISE.idStatut();
        ordreMission.changerStatut(statutOrdreApres);
        ordreMissionRepository.save(ordreMission);

        boolean favorable = ResultatDecision.FAVORABLE.equals(resultat);

        String statutSignalementAvant = signalement.getIdStatut();
        String statutSignalementApres = Statuts.Signalement.ORDRE_MISSION_VISE.idStatut();
        if (!favorable) {
            statutSignalementApres = Statuts.Signalement.ANNULE.idStatut();
        }
        signalement.changerStatut(statutSignalementApres, Temps.maintenant());
        signalementRepository.save(signalement);
        historiqueActionService.enregistrer(
                    TypeObjet.SIGNALEMENT.name(),
                    signalement.getIdSignalement(),
                    "VISER_ORDRE_MISSION",
                    "",
                    idUtilisateur,
                    statutSignalementAvant,
                    statutSignalementApres);

            historiqueActionService.enregistrer(
                TypeObjet.ORDRE_MISSION.name(),
                ordreMission.getIdOrdreMission(),
                "VISER_MAIRE",
                "",
                idUtilisateur,
                statutOrdreAvant,
                statutOrdreApres);
        }

        
    
}
