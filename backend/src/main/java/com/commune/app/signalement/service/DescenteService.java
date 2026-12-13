package com.commune.app.signalement.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.PointGeographique;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeDescente;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.dto.DescenteRequest;
import com.commune.app.signalement.dto.DescenteResponse;
import com.commune.app.signalement.dto.OrdreMissionDescenteResponse;
import com.commune.app.signalement.entity.Descente;
import com.commune.app.signalement.repository.DescentePointRepository;
import com.commune.app.signalement.repository.DescenteRepository;
import com.commune.app.signalement.repository.OrdreMissionDescenteRepository;
import com.commune.app.socle.repository.AgentRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import java.util.HashSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DescenteService {

    private final DescenteRepository descenteRepository;
    private final DescentePointRepository descentePointRepository;
    private final OrdreMissionDescenteRepository ordreMissionRepository;
    private final AgentRepository agentRepository;
    private final HistoriqueActionService historiqueActionService;

    public DescenteService(
            DescenteRepository descenteRepository,
            DescentePointRepository descentePointRepository,
            OrdreMissionDescenteRepository ordreMissionRepository,
            AgentRepository agentRepository,
            HistoriqueActionService historiqueActionService) {
        this.descenteRepository = descenteRepository;
        this.descentePointRepository = descentePointRepository;
        this.ordreMissionRepository = ordreMissionRepository;
        this.agentRepository = agentRepository;
        this.historiqueActionService = historiqueActionService;
    }

    // Métier : enregistre une descente et son historique dans une transaction.
    @Transactional
    public DescenteResponse enregistrerDescente(DescenteRequest requete, String idUtilisateur) {
        if (requete == null) {
            throw AuthException.formulaire("Les informations de la descente sont obligatoires.", null);
        }
        requete.valider();
        DescenteRequest donnees = requete.normalisee();
        if (idUtilisateur == null || idUtilisateur.isBlank()) {
            throw AuthException.permissionRefusee();
        }

        if (donnees.idOrdreMission() != null) {
            String statutOrdre = ordreMissionRepository
                    .trouverStatutPourModification(donnees.idOrdreMission())
                    .orElseThrow(() -> AuthException.formulaire(
                            "L'ordre de mission sélectionné est introuvable.",
                            "idOrdreMission"));
            if (!Statuts.OrdreMission.VISE.idStatut().equals(statutOrdre)) {
                throw AuthException.statutIncompatible(
                        "Seul un ordre de mission visé peut être associé à une descente.");
            }
        }

        if (!donnees.idAgents().isEmpty()
                && agentRepository.findAllById(donnees.idAgents()).size() != donnees.idAgents().size()) {
            throw AuthException.formulaire(
                    "Un ou plusieurs agents sélectionnés sont introuvables.",
                    "idAgents");
        }

        Descente descente = new Descente(
                descenteRepository.genererId(),
                TypeDescente.depuis(donnees.type()).name(),
                donnees.localite(),
                donnees.dateDescenteAnalysee(),
                donnees.heureArriveeAnalysee(),
                donnees.heureDepartAnalysee(),
                donnees.observations(),
                donnees.idOrdreMission(),
                new HashSet<>(donnees.idAgents()),idUtilisateur);
        descenteRepository.saveAndFlush(descente);

        PointGeographique point = donnees.point();
        if (point != null) {
            descentePointRepository.enregistrer(descente.getIdDescente(), point);
        }

        historiqueActionService.enregistrer(
                TypeObjet.DESCENTE.name(),
                descente.getIdDescente(),
                "ENREGISTRER",
                null,
                idUtilisateur,
                null,
                null);

        return DescenteResponse.fromEntity(descente, point);
    }

    // Métier : liste les ordres visés proposés pour une descente.
    @Transactional(readOnly = true)
    public List<OrdreMissionDescenteResponse> listerOrdresMissionVises() {
        return ordreMissionRepository.listerOrdresVises(Statuts.OrdreMission.VISE.idStatut());
    }
}
