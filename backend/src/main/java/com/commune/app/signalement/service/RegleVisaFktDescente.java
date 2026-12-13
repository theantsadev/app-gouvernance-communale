package com.commune.app.signalement.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeObjet;
import com.commune.app.commun.TypeVisa;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.entity.Descente;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.entity.OrdreMission;
import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.repository.DescenteRepository;
import com.commune.app.socle.repository.InterventionRepository;
import com.commune.app.socle.repository.OrdreMissionRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import com.commune.app.socle.service.RegleVisa;

import org.springframework.stereotype.Component;

// Métier : visa du chef FKT sur une descente (SIG-006).
@Component
public class RegleVisaFktDescente implements RegleVisa {

    private static final String ACTION_REALISER = "REALISER";
    private static final String ACTION_REALISER_INTERVENTION = "REALISER_INTERVENTION";

    private final DescenteRepository descenteRepository;
    private final OrdreMissionRepository ordreMissionRepository;
    private final InterventionRepository interventionRepository;
    private final SignalementRepository signalementRepository;
    private final HistoriqueActionService historiqueActionService;

    public RegleVisaFktDescente(
            DescenteRepository descenteRepository,
            OrdreMissionRepository ordreMissionRepository,
            InterventionRepository interventionRepository,
            SignalementRepository signalementRepository,
            HistoriqueActionService historiqueActionService) {
        this.descenteRepository = descenteRepository;
        this.ordreMissionRepository = ordreMissionRepository;
        this.interventionRepository = interventionRepository;
        this.signalementRepository = signalementRepository;
        this.historiqueActionService = historiqueActionService;
    }

    @Override
    public TypeVisa typeVisa() {
        return TypeVisa.VISA_FKT_DESCENTE;
    }

    // Métier : vérifie les préconditions avant la création du visa, en verrouillant les objets concernés.
    @Override
    public void verifier(String idObjet) {
        Descente descente = descenteRepository.findById(idObjet)
                .orElseThrow(AuthException::descenteIntrouvable);
        OrdreMission ordre = chargerOrdre(descente);
        Intervention intervention = interventionRepository.findPourModification(ordre.getIdIntervention())
                .orElseThrow(AuthException::interventionIntrouvable);
        String statut = intervention.getIdStatut();
        if (!Statuts.Intervention.EN_COURS.idStatut().equals(statut)
                && !Statuts.Intervention.REALISEE.idStatut().equals(statut)) {
            throw AuthException.statutIncompatible(
                    "L'intervention doit être « En cours » ou « Réalisée » pour viser la descente.");
        }
        verifierTypeObjet(intervention);
        verifierAgents(descente, intervention);

        if (Statuts.Intervention.EN_COURS.idStatut().equals(statut)) {
            chargerSignalement(intervention);
        }
    }

    // Métier : le premier visa passe l'intervention à « Réalisée » et le signalement à « Intervention réalisée ».
    @Override
    public void appliquer(String idObjet, String idUtilisateur) {
        Descente descente = descenteRepository.findById(idObjet)
                .orElseThrow(AuthException::descenteIntrouvable);
        OrdreMission ordre = chargerOrdre(descente);
        Intervention intervention = interventionRepository.findPourModification(ordre.getIdIntervention())
                .orElseThrow(AuthException::interventionIntrouvable);
        if (Statuts.Intervention.REALISEE.idStatut().equals(intervention.getIdStatut())) {
            return;
        }
        if (!Statuts.Intervention.EN_COURS.idStatut().equals(intervention.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "L'intervention doit être « En cours » ou « Réalisée » pour viser la descente.");
        }
        verifierTypeObjet(intervention);
        verifierAgents(descente, intervention);
        Signalement signalement = chargerSignalement(intervention);

        String idStatutInterventionAvant = intervention.getIdStatut();
        String idStatutInterventionApres = Statuts.Intervention.REALISEE.idStatut();
        intervention.changerStatut(idStatutInterventionApres);
        interventionRepository.save(intervention);
        historiqueActionService.enregistrer(
                TypeObjet.INTERVENTION.name(), intervention.getIdIntervention(), ACTION_REALISER, null,
                idUtilisateur, idStatutInterventionAvant, idStatutInterventionApres);

        String idStatutSignalementAvant = signalement.getIdStatut();
        String idStatutSignalementApres = Statuts.Signalement.INTERVENTION_REALISEE.idStatut();
        signalement.changerStatut(idStatutSignalementApres, Temps.maintenant());
        signalementRepository.save(signalement);
        historiqueActionService.enregistrer(
                TypeObjet.SIGNALEMENT.name(), signalement.getIdSignalement(), ACTION_REALISER_INTERVENTION, null,
                idUtilisateur, idStatutSignalementAvant, idStatutSignalementApres);
    }

    private void verifierAgents(Descente descente, Intervention intervention) {
        if (!intervention.getAgents().stream()
                .map(Agent::getIdAgent)
                .collect(java.util.stream.Collectors.toSet())
                .containsAll(descente.getIdAgents())) {
            throw AuthException.statutIncompatible(
                    "Les agents présents sur la descente doivent être affectés à l'intervention.");
        }
    }

    private void verifierTypeObjet(Intervention intervention) {
        if (!TypeObjet.SIGNALEMENT.name().equals(intervention.getTypeObjet())) {
            throw AuthException.formulaire("Ce type d'objet n'est pas encore pris en charge.", "typeObjet");
        }
    }

    private Signalement chargerSignalement(Intervention intervention) {
        verifierTypeObjet(intervention);
        Signalement signalement = signalementRepository.findPourModification(intervention.getIdObjet())
                .orElseThrow(AuthException::signalementIntrouvable);
        if (!Statuts.Signalement.ORDRE_MISSION_VISE.idStatut().equals(signalement.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "Le signalement doit être en « Ordre de mission visé » pour réaliser l'intervention.");
        }
        return signalement;
    }

    private OrdreMission chargerOrdre(Descente descente) {
        if (descente.getIdOrdreMission() == null) {
            throw AuthException.formulaire("Cette descente n'est pas rattachée à un ordre de mission.", "idObjet");
        }
        OrdreMission ordre = ordreMissionRepository.findPourModification(descente.getIdOrdreMission())
                .orElseThrow(AuthException::ordreMissionIntrouvable);
        if (!Statuts.OrdreMission.VISE.idStatut().equals(ordre.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "L'ordre de mission doit être visé pour viser la descente.");
        }
        return ordre;
    }
}