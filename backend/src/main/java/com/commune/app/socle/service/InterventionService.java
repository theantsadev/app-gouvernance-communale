package com.commune.app.socle.service;

import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeObjet;
import com.commune.app.socle.dto.PlanificationRequest;
import com.commune.app.socle.dto.PlanificationResponse;
import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Intervention;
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
    private final List<RegleIntervention> regles;

    public InterventionService(InterventionRepository repo, AgentRepository agentRepository,
            HistoriqueActionService historiqueActionService, List<RegleIntervention> regles) {
        this.repo = repo;
        this.agentRepository = agentRepository;
        this.historiqueActionService = historiqueActionService;
        this.regles = regles;
    }

    @Transactional
    public PlanificationResponse creerPlanification(PlanificationRequest requete, String idUtilisateur) {
        // Controle unitaire
        requete.valider();

        // Statut de l'intervention
        String idStatut = Statuts.Intervention.PLANIFIEE.idStatut();

        // Chargement de la liste des agents à partir de leurs identifiants
        List<Agent> agents = agentRepository.findAllById(requete.agentIds());
        // Génération de l'identifiant de l'intervention
        String idIntervention = repo.genererId();

        // Application de la règle d'intervention
        RegleIntervention regle = regles.stream()
                .filter(candidate -> candidate.typeObjet().name().equals(requete.typeObjet()))
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire(
                        "Ce type de décision n'est pas encore pris en charge.",
                        "typeObjet"));
        regle.appliquer(requete.idObjet());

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

}
