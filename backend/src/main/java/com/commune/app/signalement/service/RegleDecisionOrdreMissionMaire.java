package com.commune.app.signalement.service;

import org.springframework.stereotype.Component;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.ResultatDecision;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeDecision;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.entity.OrdreMission;
import com.commune.app.socle.repository.InterventionRepository;
import com.commune.app.socle.repository.OrdreMissionRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import com.commune.app.socle.service.RegleDecision;

// Métier : décision du maire sur un ordre de mission.
@Component
public class RegleDecisionOrdreMissionMaire implements RegleDecision {

    private final OrdreMissionRepository ordreMissionRepository;
    private final InterventionRepository interventionRepository;
    private final SignalementRepository signalementRepository;
    private final HistoriqueActionService historiqueActionService;

    public RegleDecisionOrdreMissionMaire(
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
    public TypeDecision typeDecision() {
        return TypeDecision.DECISION_ORDRE_MISSION_MAIRE;
    }

    @Override
    public void appliquer(String idObjet, ResultatDecision resultat, String motif, String idUtilisateur) {
        OrdreMission ordreMission = ordreMissionRepository.findPourModification(idObjet)
                .orElseThrow(AuthException::ordreMissionIntrouvable);
        if (!Statuts.OrdreMission.ETABLI.idStatut().equals(ordreMission.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "L'ordre de mission n'est pas en attente de la décision du maire.");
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
        String statutOrdreApres = resultat == ResultatDecision.FAVORABLE
                ? Statuts.OrdreMission.VISE.idStatut()
                : Statuts.OrdreMission.REFUSE.idStatut();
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
                    motif,
                    idUtilisateur,
                    statutSignalementAvant,
                    statutSignalementApres);
        

        historiqueActionService.enregistrer(
                TypeObjet.ORDRE_MISSION.name(),
                ordreMission.getIdOrdreMission(),
                "DECIDER_MAIRE",
                motif,
                idUtilisateur,
                statutOrdreAvant,
                statutOrdreApres);

                }
}

