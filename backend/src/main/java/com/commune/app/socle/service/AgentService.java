package com.commune.app.socle.service;

import com.commune.app.commun.AuthException;
import com.commune.app.socle.dto.AgentRequest;
import com.commune.app.socle.dto.AgentResponse;
import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Fkt;
import com.commune.app.socle.entity.ServiceCommunal;
import com.commune.app.socle.repository.AgentRepository;

import java.util.List;


import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgentService {

    private final AgentRepository agentRepository;
    private final ReferentielService referentielService;
    private static final int TAILLE_PAGE_AGENTS = 20;

    public AgentService(AgentRepository agentRepository, ReferentielService referentielService) {
        this.agentRepository = agentRepository;
        this.referentielService = referentielService;
    }

    // Métier : liste toutes les fiches agents, actives ou non.
    @Transactional(readOnly = true)
    public List<AgentResponse> listerAgents() {
        return agentRepository.findAllByOrderByNomAscPrenomAsc()
                .stream()
                .map(AgentResponse::fromEntity)
                .toList();
    }

    // Métier : retourne une fiche agent.
    @Transactional(readOnly = true)
    public AgentResponse consulterAgent(String idAgent) {
        return AgentResponse.fromEntity(chargerAgentExistant(idAgent));
    }

    @Transactional
    public AgentResponse creerAgent(AgentRequest requete) {
        // Métier : contrôle unitaire des champs.
        requete.valider();
        AgentRequest donnees = requete.normalisee();

        // Métier : contrôle complexe du matricule unique.
        if (agentRepository.existsByMatriculeIgnoreCase(donnees.matricule())) {
            throw AuthException.formulaire("Ce matricule est déjà utilisé.", "matricule");
        }

        // Métier : recherche du service et du FKT d'affectation.
        ServiceCommunal service = referentielService.findServiceActif(donnees.idService());
        Fkt fkt = referentielService.findFktActifOuNull(donnees.idFkt());

        Agent agent = new Agent(
                agentRepository.genererId(),
                donnees.matricule(),
                donnees.nom(),
                donnees.prenom(),
                donnees.fonction(),
                donnees.telephone(),
                service,
                fkt);

        // Base : enregistre l'agent.
        agentRepository.save(agent);
        return AgentResponse.fromEntity(agent);
    }

    @Transactional
    public AgentResponse modifierAgent(String idAgent, AgentRequest requete) {
        // Métier : contrôle unitaire des champs.
        requete.valider();
        AgentRequest donnees = requete.normalisee();

        Agent agent = chargerAgentExistant(idAgent);

        // Métier : contrôle complexe du matricule unique (hors cet agent).
        if (agentRepository.existsByMatriculeIgnoreCaseAndIdAgentNot(donnees.matricule(), idAgent)) {
            throw AuthException.formulaire("Ce matricule est déjà utilisé.", "matricule");
        }

        // Métier : recherche du service et du FKT d'affectation.
        ServiceCommunal service = referentielService.findServiceActif(donnees.idService());
        Fkt fkt = referentielService.findFktActifOuNull(donnees.idFkt());

        agent.modifier(
                donnees.matricule(),
                donnees.nom(),
                donnees.prenom(),
                donnees.fonction(),
                donnees.telephone(),
                donnees.disponible(),
                service,
                fkt);

        // Base : enregistre les modifications.
        agentRepository.save(agent);
        return AgentResponse.fromEntity(agent);
    }

    // Métier : désactive un agent actif, sans jamais le supprimer.
    @Transactional
    public void desactiverAgent(String idAgent) {
        Agent agent = chargerAgentExistant(idAgent);
        if (!agent.isActif()) {
            throw AuthException.agentDejaDesactive();
        }
        agent.desactiver();

        // Base : enregistre la désactivation.
        agentRepository.save(agent);
    }

    // Métier : centralise la recherche d'une fiche agent.
    private Agent chargerAgentExistant(String idAgent) {
        return agentRepository.findById(idAgent)
                .orElseThrow(AuthException::agentIntrouvable);
    }

    public List<AgentResponse> rechercherAgents(String recherche) {
        if (recherche == null || recherche.trim().length() < 2) {
            throw AuthException.formulaire(
                    "Saisissez au moins deux caractères pour rechercher un agent.",
                    "recherche");
        }
        if (recherche.trim().length() > 100) {
            throw AuthException.formulaire(
                    "La recherche ne doit pas dépasser 100 caractères.",
                    "recherche");
        }

        String texte = recherche.trim()
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        String motif = "%" + texte + "%";
        return agentRepository.rechercher(motif, PageRequest.of(0, TAILLE_PAGE_AGENTS))
                .stream()
                .map(AgentResponse::fromEntity)
                .toList();
    }
}