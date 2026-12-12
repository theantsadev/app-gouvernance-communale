package com.commune.app.socle.service;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeObjet;
import com.commune.app.socle.dto.ClotureRequest;
import com.commune.app.socle.dto.ClotureResponse;
import com.commune.app.socle.dto.InterventionResponse;
import com.commune.app.socle.dto.PlanificationRequest;
import com.commune.app.socle.dto.PlanificationResponse;
import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.entity.Statut;
import com.commune.app.socle.repository.AgentRepository;
import com.commune.app.socle.repository.InterventionRepository;

/**
 * InterventionService
 */
@Service
public class InterventionService {

    private final InterventionRepository repo;
    private final AgentRepository agentRepository;
    private final HistoriqueActionService historiqueActionService;
    private final ReferentielService referentielService;
    private final List<ReglePlanificationIntervention> reglesPlanification;
    private final Map<TypeObjet, RegleClotureIntervention> reglesCloture;

    public InterventionService(InterventionRepository repo, AgentRepository agentRepository,
            HistoriqueActionService historiqueActionService, ReferentielService referentielService,
            List<ReglePlanificationIntervention> reglesPlanification,
            List<RegleClotureIntervention> reglesIntervention) {
        this.repo = repo;
        this.agentRepository = agentRepository;
        this.historiqueActionService = historiqueActionService;
        this.referentielService = referentielService;
        this.reglesPlanification = reglesPlanification;
        Map<TypeObjet, RegleClotureIntervention> reglesParType = new EnumMap<>(TypeObjet.class);
        for (RegleClotureIntervention regle : reglesIntervention) {
            reglesParType.put(regle.typeObjet(), regle);
        }
        this.reglesCloture = Map.copyOf(reglesParType);
    }

    @Transactional
    public PlanificationResponse creerPlanification(
            PlanificationRequest requete, String idUtilisateur, String idServiceUtilisateur) {
        // Controle unitaire
        requete.valider();

        // Statut de l'intervention
        String idStatut = Statuts.Intervention.PLANIFIEE.idStatut();

        // Chargement de la liste des agents à partir de leurs identifiants
        List<Agent> agents = agentRepository.findAllById(requete.agentIds());
        // Génération de l'identifiant de l'intervention
        String idIntervention = repo.genererId();

        // Application de la règle d'intervention
        ReglePlanificationIntervention regle = reglesPlanification.stream()
                .filter(candidate -> candidate.typeObjet().name().equals(requete.typeObjet()))
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire(
                        "Ce type de décision n'est pas encore pris en charge.",
                        "typeObjet"));
        regle.planifier(requete.idObjet(), idUtilisateur, idServiceUtilisateur);

        // Création de l'intervention
        Intervention intervention = new Intervention(
                idIntervention,
                requete.typeObjet(),
                requete.idObjet(),
                requete.datePrevue(),
                idStatut,
                idUtilisateur,
                new HashSet<>(agents));

        // Persistance de l'intervention
        repo.save(intervention);

        historiqueActionService.enregistrer(
                TypeObjet.INTERVENTION.name(),
                intervention.getIdIntervention(),
                "CREER",
                null,
                idUtilisateur,
                null,
                idStatut);

        return PlanificationResponse.fromEntity(intervention);
    }

    @Transactional
    public ClotureResponse cloturerIntervention(
            String idIntervention,
            ClotureRequest requete,
            String idUtilisateur,
            String idServiceUtilisateur) {
        if (requete == null) {
            throw AuthException.formulaire("Les informations de clôture sont obligatoires.", null);
        }
        requete.valider();
        ClotureRequest requeteNormalisee = requete.normalisee();
        if (idUtilisateur == null || idUtilisateur.isBlank()) {
            throw AuthException.permissionRefusee();
        }

        Intervention intervention = repo.findPourModification(idIntervention)
                .orElseThrow(AuthException::interventionIntrouvable);

        String statutAvant = intervention.getIdStatut();
        if (!Statuts.Intervention.REALISEE.idStatut().equals(statutAvant)) {
            throw AuthException.statutIncompatible(
                    "L'intervention doit être « Réalisée » avant sa clôture.");
        }

        RegleClotureIntervention regle = reglesCloture.entrySet().stream()
                .filter(entree -> entree.getKey().name().equals(intervention.getTypeObjet()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire(
                        "Ce type d'objet n'est pas encore pris en charge.",
                        "typeObjet"));
        regle.cloturer(intervention.getIdObjet(), idUtilisateur, idServiceUtilisateur);

        String statutApres = Statuts.Intervention.CLOTUREE.idStatut();
        intervention.cloturer(
                requeteNormalisee.rapport(),
                requeteNormalisee.coutReel(),
                requeteNormalisee.dateClotureAnalysee(),
                statutApres);
        repo.save(intervention);
        historiqueActionService.enregistrer(
                TypeObjet.INTERVENTION.name(),
                idIntervention,
                "CLOTURER",
                null,
                idUtilisateur,
                statutAvant,
                statutApres);

        Statut statut = referentielService.findStatut(statutApres);
        return new ClotureResponse(
                intervention.getIdIntervention(),
                statutApres,
                statut.getLibelle(),
                intervention.getRapport(),
                intervention.getCoutReel(),
                intervention.getDateCloture());
    }

    @Transactional(readOnly = true)
    public InterventionResponse consulterIntervention(String idIntervention) {
        Intervention intervention = repo.findById(idIntervention)
                .orElseThrow(AuthException::interventionIntrouvable);
        return InterventionResponse.fromEntity(
                intervention,
                referentielService.findStatut(intervention.getIdStatut()));
    }

    @Transactional(readOnly = true)
    public List<InterventionResponse> listerInterventions(String typeObjet, String idObjet) {
        return repo.findByTypeObjetAndIdObjetOrderByDatePrevueAsc(typeObjet, idObjet)
                .stream()
                .map(intervention -> InterventionResponse.fromEntity(
                        intervention,
                        referentielService.findStatut(intervention.getIdStatut())))
                .toList();
    }

}
