package com.commune.app.signalement.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import com.commune.app.socle.service.ReglePlanificationIntervention;

//Métier : planification d'une intervention pour un signalement (SIG-015).
@Component
public class ReglePlanificationInterventionSignalement implements ReglePlanificationIntervention {
    private final SignalementRepository signalementRepository;
    private final String ACTION_PLANIFIER = "PLANIFIER_INTERVENTION_SIGNALEMENT";
    private final HistoriqueActionService historiqueActionService;

    public ReglePlanificationInterventionSignalement(SignalementRepository signalementRepository,
            HistoriqueActionService historiqueActionService) {
        this.signalementRepository = signalementRepository;
        this.historiqueActionService = historiqueActionService;
    }

    @Override
    public void planifier(String idObjet, String idUtilisateur, String idServiceUtilisateur) {
        // Récupération du signalement
        Signalement signalement = signalementRepository.findPourModification(idObjet)
                .orElseThrow(() -> new RuntimeException("Signalement introuvable pour l'identifiant : " + idObjet));

        if (idServiceUtilisateur != null && !idServiceUtilisateur.equals(signalement.getIdService())) {
            throw AuthException.permissionRefusee();
        }

        if (signalement.getIdStatut() == null
                || !Statuts.Signalement.DEPENSE_AUTORISEE.idStatut().equals(signalement.getIdStatut()) && !Statuts.Signalement.QUALIFIE.idStatut().equals(signalement.getIdStatut())) {
            System.out.println("Signalement statut : " + signalement.getIdStatut());
            throw new RuntimeException(
                    "Le signalement n'est pas dans un statut permettant la planification de l'intervention.");
        }
        signalement.changerStatut(Statuts.Signalement.INTERVENTION_PLANIFIEE.idStatut(), LocalDateTime.now());
        signalementRepository.save(signalement);

        historiqueActionService.enregistrer(idObjet, typeObjet().name(), ACTION_PLANIFIER,
                "Planification de l'intervention pour le signalement", idUtilisateur,
                Statuts.Signalement.DEPENSE_AUTORISEE.idStatut(),
                Statuts.Signalement.INTERVENTION_PLANIFIEE.idStatut());

    }

    @Override
    public TypeObjet typeObjet() {
        return TypeObjet.SIGNALEMENT;
    }
}
