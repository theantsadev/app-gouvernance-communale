package com.commune.app.socle.controller;

import com.commune.app.socle.dto.DecisionRequest;
import com.commune.app.socle.dto.DecisionResponse;
import com.commune.app.socle.security.CustomUserDetails;
import com.commune.app.socle.service.DecisionService;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/socle/decisions")
public class DecisionController {

    private final DecisionService decisionService;

    public DecisionController(DecisionService decisionService) {
        this.decisionService = decisionService;
    }

    // Intégration : exposition de l'enregistrement d'une décision (multipart, scan
    // papier facultatif).
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DecisionResponse> enregistrerDecision(
            @RequestParam(required = false) String typeDecision,
            @RequestParam(required = false) String idObjet,
            @RequestParam(required = false) String resultat,
            @RequestParam(required = false) String motif,
            @RequestParam(required = false) String decideurNom,
            @RequestParam(required = false) String dateDecision,
            @RequestParam(required = false) String mode,
            @RequestParam(value = "fichier", required = false) MultipartFile fichier,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        DecisionRequest requete = new DecisionRequest(
                typeDecision,
                idObjet,
                resultat,
                motif,
                decideurNom,
                dateDecision,
                mode);
        return ResponseEntity.ok(decisionService.enregistrerDecision(
                requete,
                fichier,
                customUserDetails.getUtilisateur().getIdUtilisateur()));
    }

    // Intégration : exposition de la liste des décisions d'un objet.
    @GetMapping
    public ResponseEntity<List<DecisionResponse>> listerDecisions(
            @RequestParam String typeObjet,
            @RequestParam String idObjet) {
        return ResponseEntity.ok(decisionService.listerDecisions(typeObjet, idObjet));
    }
}
