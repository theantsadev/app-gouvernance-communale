package com.commune.app.socle.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.PointGeographique;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeDescente;
import com.commune.app.commun.TypeObjet;
import com.commune.app.socle.dto.DescenteRequest;
import com.commune.app.socle.dto.DescenteResponse;
import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Descente;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.entity.OrdreMission;
import com.commune.app.socle.repository.AgentRepository;
import com.commune.app.socle.repository.DescenteRepository;
import com.commune.app.socle.repository.InterventionRepository;
import com.commune.app.socle.repository.OrdreMissionRepository;
import com.commune.app.socle.repository.PointRepository;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DescenteService {

    private final DescenteRepository descenteRepository;
    private final PointRepository pointRepository;
    private final OrdreMissionRepository ordreMissionRepository;
    private final InterventionRepository interventionRepository;
    private final AgentRepository agentRepository;
    private final HistoriqueActionService historiqueActionService;
    private final Map<TypeObjet, RegleEnregistrementDescente> regles;

    public DescenteService(
            DescenteRepository descenteRepository,
            PointRepository pointRepository,
            OrdreMissionRepository ordreMissionRepository,
            InterventionRepository interventionRepository,
            AgentRepository agentRepository,
            HistoriqueActionService historiqueActionService,
            List<RegleEnregistrementDescente> reglesEnregistrement) {
        this.descenteRepository = descenteRepository;
        this.pointRepository = pointRepository;
        this.ordreMissionRepository = ordreMissionRepository;
        this.interventionRepository = interventionRepository;
        this.agentRepository = agentRepository;
        this.historiqueActionService = historiqueActionService;
        Map<TypeObjet, RegleEnregistrementDescente> reglesParType = new EnumMap<>(TypeObjet.class);
        for (RegleEnregistrementDescente regle : reglesEnregistrement) {
            reglesParType.put(regle.typeObjet(), regle);
        }
        this.regles = Map.copyOf(reglesParType);
    }

    // Métier : enregistre une descente et son historique dans une transaction.
    @Transactional
    public DescenteResponse enregistrerDescente(
            DescenteRequest requete,
            String idUtilisateur,
            String idServiceUtilisateur) {
        if (requete == null) {
            throw AuthException.formulaire("Les informations de la descente sont obligatoires.", null);
        }
        requete.valider();
        DescenteRequest donnees = requete.normalisee();
        if (idUtilisateur == null || idUtilisateur.isBlank()) {
            throw AuthException.permissionRefusee();
        }

        OrdreMission ordreMission = ordreMissionRepository.findPourModification(donnees.idOrdreMission())
                .orElseThrow(AuthException::ordreMissionIntrouvable);
        if (!Statuts.OrdreMission.VISE.idStatut().equals(ordreMission.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "Seul un ordre de mission visé peut être associé à une descente.");
        }

        Intervention intervention = interventionRepository.findPourModification(ordreMission.getIdIntervention())
                .orElseThrow(AuthException::interventionIntrouvable);
        String statutInterventionAvant = intervention.getIdStatut();
        boolean interventionPlanifiee = Statuts.Intervention.PLANIFIEE.idStatut().equals(statutInterventionAvant);
        if (!interventionPlanifiee
                && !Statuts.Intervention.EN_COURS.idStatut().equals(statutInterventionAvant)) {
            throw AuthException.statutIncompatible(
                    "L'intervention doit être « Planifiée » ou « En cours » pour enregistrer une descente.");
        }

        LocalDate dateDescente = donnees.dateDescenteAnalysee();
        if (dateDescente.isBefore(ordreMission.getDateEmission())) {
            throw AuthException.formulaire(
                    "La date de la descente ne peut pas être antérieure à la date d'émission de l'ordre de mission.",
                    "dateDescente");
        }

        Set<String> idAgentsIntervention = intervention.getAgents().stream()
                .map(Agent::getIdAgent)
                .collect(java.util.stream.Collectors.toSet());
        if (!idAgentsIntervention.containsAll(donnees.idAgents())) {
            throw AuthException.formulaire(
                    "Les agents présents doivent être affectés à l'intervention.",
                    "idAgents");
        }
        List<Agent> agents = agentRepository.findAllById(donnees.idAgents());
        if (agents.size() != donnees.idAgents().size()) {
            throw AuthException.formulaire(
                    "Un ou plusieurs agents sélectionnés sont introuvables.",
                    "idAgents");
        }

        TypeObjet typeObjet = TypeObjet.depuis(intervention.getTypeObjet());
        RegleEnregistrementDescente regle = regles.get(typeObjet);
        if (regle == null) {
            throw AuthException.formulaire(
                    "Ce type d'objet n'est pas encore pris en charge.",
                    "typeObjet");
        }
        regle.verifier(intervention.getIdObjet(), idUtilisateur, idServiceUtilisateur);

        Descente descente = new Descente(
                descenteRepository.genererId(),
                TypeDescente.MISSION.name(),
                donnees.localite(),
                dateDescente,
                donnees.heureArriveeAnalysee(),
                donnees.heureDepartAnalysee(),
                donnees.observations(),
                ordreMission.getIdOrdreMission(),
                new HashSet<>(donnees.idAgents()),
                idUtilisateur);
        descenteRepository.saveAndFlush(descente);

        PointGeographique point = donnees.point();
        if (point != null) {
            pointRepository.enregistrer(TypeObjet.DESCENTE, descente.getIdDescente(), point);
        }

        if (interventionPlanifiee) {
            String statutInterventionApres = Statuts.Intervention.EN_COURS.idStatut();
            intervention.changerStatut(statutInterventionApres);
            interventionRepository.save(intervention);
            historiqueActionService.enregistrer(
                    TypeObjet.INTERVENTION.name(),
                    intervention.getIdIntervention(),
                    "DEMARRER",
                    null,
                    idUtilisateur,
                    statutInterventionAvant,
                    statutInterventionApres);
        }

        historiqueActionService.enregistrer(
                TypeObjet.DESCENTE.name(),
                descente.getIdDescente(),
                "ENREGISTRER",
                null,
                idUtilisateur,
                null,
                null);

        return DescenteResponse.fromEntity(
                descente,
                intervention.getIdIntervention(),
                point,
                agents);
    }

    // Métier : retourne une descente avec son point et les agents présents.
    @Transactional(readOnly = true)
    public DescenteResponse consulterDescente(String idDescente) {
        Descente descente = descenteRepository.findById(idDescente)
                .orElseThrow(AuthException::descenteIntrouvable);
        OrdreMission ordreMission = ordreMissionRepository.findById(descente.getIdOrdreMission())
                .orElseThrow(AuthException::ordreMissionIntrouvable);
        return reponse(descente, ordreMission);
    }

    // Métier : liste les descentes d'un ordre de mission dans l'ordre des identifiants.
    @Transactional(readOnly = true)
    public List<DescenteResponse> listerDescentes(String idOrdreMission) {
        List<Descente> descentes = descenteRepository.findByIdOrdreMissionOrderByIdDescenteAsc(idOrdreMission);
        if (descentes.isEmpty()) {
            return List.of();
        }
        OrdreMission ordreMission = ordreMissionRepository.findById(idOrdreMission)
                .orElseThrow(AuthException::ordreMissionIntrouvable);
        return descentes.stream()
                .map(descente -> reponse(descente, ordreMission))
                .toList();
    }

    private DescenteResponse reponse(Descente descente, OrdreMission ordreMission) {
        return DescenteResponse.fromEntity(
                descente,
                ordreMission.getIdIntervention(),
                pointRepository.lire(TypeObjet.DESCENTE, descente.getIdDescente()).orElse(null),
                agentRepository.findAllById(descente.getIdAgents()));
    }
}
