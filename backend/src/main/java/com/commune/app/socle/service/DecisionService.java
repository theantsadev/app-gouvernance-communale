package com.commune.app.socle.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.ModeSaisie;
import com.commune.app.commun.ResultatDecision;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeDecision;
import com.commune.app.commun.TypeObjet;
import com.commune.app.socle.dto.DecisionRequest;
import com.commune.app.socle.dto.DecisionResponse;
import com.commune.app.socle.entity.Decision;
import com.commune.app.socle.repository.DecisionRepository;
import com.commune.app.socle.repository.ObjetExistenceRepository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DecisionService {

    private static final String CATEGORIE_DECISION_PAPIER = "Décision papier";

    private final DecisionRepository decisionRepository;
    private final ObjetExistenceRepository objetExistenceRepository;
    private final PieceJointeService pieceJointeService;
    private final List<RegleDecision> regles;

    public DecisionService(
            DecisionRepository decisionRepository,
            ObjetExistenceRepository objetExistenceRepository,
            PieceJointeService pieceJointeService,
            List<RegleDecision> regles) {
        this.decisionRepository = decisionRepository;
        this.objetExistenceRepository = objetExistenceRepository;
        this.pieceJointeService = pieceJointeService;
        this.regles = regles;
    }

    @Transactional
    public DecisionResponse enregistrerDecision(
            DecisionRequest requete,
            MultipartFile fichier,
            String idUtilisateur) {
        // Métier : contrôle unitaire des champs.
        requete.valider();
        DecisionRequest donnees = requete.normalisee();
        TypeDecision typeDecision = TypeDecision.depuis(donnees.typeDecision());
        ResultatDecision resultat = ResultatDecision.depuis(donnees.resultat());
        ModeSaisie mode = ModeSaisie.depuis(donnees.mode());
        TypeObjet typeObjet = typeDecision.typeObjet();

        // Métier : contrôle complexe, une décision papier exige son scan.
        if (mode == ModeSaisie.PAPIER && (fichier == null || fichier.isEmpty())) {
            throw AuthException.formulaire("Le scan de la décision papier est obligatoire.", "fichier");
        }

        // Métier : l'objet doit exister et ne pas avoir déjà reçu cette décision.
        if (!objetExistenceRepository.existe(typeObjet, donnees.idObjet())) {
            throw AuthException.objetIntrouvable();
        }
        if (decisionRepository.existsByTypeObjetAndIdObjetAndTypeDecision(
                typeObjet.name(), donnees.idObjet(), typeDecision.name())) {
            throw AuthException.decisionDejaEnregistree();
        }

        RegleDecision regle = regles.stream()
                .filter(candidate -> candidate.typeDecision() == typeDecision)
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire(
                        "Ce type de décision n'est pas encore pris en charge.",
                        "typeDecision"));
        regle.appliquer(donnees.idObjet(), resultat, donnees.motif(), idUtilisateur);

        LocalDateTime dateDecision = donnees.dateDecisionAnalysee();
        Decision decision = new Decision(
                decisionRepository.genererId(),
                typeObjet.name(),
                donnees.idObjet(),
                typeDecision.name(),
                resultat.name(),
                donnees.motif(),
                donnees.decideurNom(),
                dateDecision != null ? dateDecision : Temps.maintenant(),
                mode.name(),
                idUtilisateur);

        // Base : enregistre la décision avant d'y rattacher son scan.
        decisionRepository.saveAndFlush(decision);

        // Métier : en mode papier, le scan est rattaché à la décision dans la même transaction.
        if (mode == ModeSaisie.PAPIER) {
            pieceJointeService.ajouterPieceJointe(
                    TypeObjet.DECISION.name(),
                    decision.getIdDecision(),
                    CATEGORIE_DECISION_PAPIER,
                    fichier,
                    idUtilisateur);
        }

        return DecisionResponse.fromEntity(decision);
    }

    // Métier : liste les décisions d'un objet, de la plus ancienne à la plus récente.
    @Transactional(readOnly = true)
    public List<DecisionResponse> listerDecisions(String typeObjet, String idObjet) {
        TypeObjet type = TypeObjet.depuis(typeObjet);
        return decisionRepository.findByTypeObjetAndIdObjetOrderByDateDecisionAsc(type.name(), idObjet)
                .stream()
                .map(DecisionResponse::fromEntity)
                .toList();
    }
}
