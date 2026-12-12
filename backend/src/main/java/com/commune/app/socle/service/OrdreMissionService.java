package com.commune.app.socle.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.MoyenTransport;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeObjet;
import com.commune.app.socle.dto.OrdreMissionRequest;
import com.commune.app.socle.dto.OrdreMissionResponse;
import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.entity.OrdreMission;
import com.commune.app.socle.entity.Statut;
import com.commune.app.socle.repository.InterventionRepository;
import com.commune.app.socle.repository.OrdreMissionRepository;

// Métier : établissement et consultation des ordres de mission.
@Service
public class OrdreMissionService {

    private final OrdreMissionRepository ordreMissionRepository;
    private final InterventionRepository interventionRepository;
    private final ReferentielService referentielService;
    private final HistoriqueActionService historiqueActionService;
    private final Map<TypeObjet, RegleEtablissementOrdreMission> regles;

    public OrdreMissionService(
            OrdreMissionRepository ordreMissionRepository,
            InterventionRepository interventionRepository,
            ReferentielService referentielService,
            HistoriqueActionService historiqueActionService,
            List<RegleEtablissementOrdreMission> reglesEtablissement) {
        this.ordreMissionRepository = ordreMissionRepository;
        this.interventionRepository = interventionRepository;
        this.referentielService = referentielService;
        this.historiqueActionService = historiqueActionService;
        Map<TypeObjet, RegleEtablissementOrdreMission> reglesParType = new EnumMap<>(TypeObjet.class);
        for (RegleEtablissementOrdreMission regle : reglesEtablissement) {
            reglesParType.put(regle.typeObjet(), regle);
        }
        this.regles = Map.copyOf(reglesParType);
    }

    @Transactional
    public OrdreMissionResponse etablirOrdreMission(
            OrdreMissionRequest requete,
            String idUtilisateur,
            String idServiceUtilisateur) {
        if (requete == null) {
            throw AuthException.formulaire("Les informations de l'ordre de mission sont obligatoires.", null);
        }
        requete.valider();
        OrdreMissionRequest donnees = requete.normalisee();
        if (idUtilisateur == null || idUtilisateur.isBlank()) {
            throw AuthException.permissionRefusee();
        }

        Intervention intervention = interventionRepository.findPourModification(donnees.idIntervention())
                .orElseThrow(AuthException::interventionIntrouvable);
        if (!Statuts.Intervention.PLANIFIEE.idStatut().equals(intervention.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "L'intervention doit être « Planifiée » pour établir un ordre de mission.");
        }

        var dernierOrdre = ordreMissionRepository
                .findFirstByIdInterventionOrderByIdOrdreMissionDesc(intervention.getIdIntervention());
        if (dernierOrdre.isPresent()
                && !Statuts.OrdreMission.REFUSE.idStatut().equals(dernierOrdre.get().getIdStatut())
                && !Statuts.OrdreMission.ANNULE.idStatut().equals(dernierOrdre.get().getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "Un ordre de mission est déjà en cours pour cette intervention.");
        }

        RegleEtablissementOrdreMission regle = regles.entrySet().stream()
                .filter(entree -> entree.getKey().name().equals(intervention.getTypeObjet()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire(
                        "Ce type d'objet n'est pas encore pris en charge.",
                        "typeObjet"));
        regle.verifier(intervention.getIdObjet(), idUtilisateur, idServiceUtilisateur);

        String statutEtabli = Statuts.OrdreMission.ETABLI.idStatut();
        OrdreMission ordreMission = new OrdreMission(
                ordreMissionRepository.genererId(),
                donnees.destination(),
                donnees.motif(),
                MoyenTransport.depuis(donnees.moyenTransport()),
                donnees.dateEmissionAnalysee(),
                statutEtabli,
                intervention.getIdIntervention(),
                idUtilisateur,
                idUtilisateur);
        ordreMissionRepository.save(ordreMission);
        historiqueActionService.enregistrer(
                TypeObjet.ORDRE_MISSION.name(),
                ordreMission.getIdOrdreMission(),
                "ETABLIR",
                null,
                idUtilisateur,
                null,
                statutEtabli);

        return reponse(ordreMission, intervention);
    }

    @Transactional(readOnly = true)
    public OrdreMissionResponse consulterOrdreMission(String idOrdreMission) {
        OrdreMission ordreMission = ordreMissionRepository.findById(idOrdreMission)
                .orElseThrow(AuthException::ordreMissionIntrouvable);
        Intervention intervention = interventionRepository.findById(ordreMission.getIdIntervention())
                .orElseThrow(AuthException::interventionIntrouvable);
        return reponse(ordreMission, intervention);
    }

    @Transactional(readOnly = true)
    public List<OrdreMissionResponse> listerOrdresMission(String idIntervention) {
        List<OrdreMission> ordres = ordreMissionRepository
                .findByIdInterventionOrderByIdOrdreMissionAsc(idIntervention);
        if (ordres.isEmpty()) {
            return List.of();
        }
        Intervention intervention = interventionRepository.findById(idIntervention)
                .orElseThrow(AuthException::interventionIntrouvable);
        return ordres.stream()
                .map(ordre -> reponse(ordre, intervention))
                .toList();
    }

    private OrdreMissionResponse reponse(OrdreMission ordreMission, Intervention intervention) {
        Statut statut = referentielService.findStatut(ordreMission.getIdStatut());
        List<Agent> agents = new ArrayList<>(intervention.getAgents());
        agents.sort(Comparator.comparing(Agent::getNom));
        return OrdreMissionResponse.fromEntity(ordreMission, statut, agents);
    }
}
