package com.commune.app.signalement.controller;

import com.commune.app.signalement.dto.PersonneResponse;
import com.commune.app.signalement.dto.QualificationRequest;
import com.commune.app.signalement.dto.SignalementRequest;
import com.commune.app.signalement.dto.SignalementResponse;
import com.commune.app.signalement.dto.SignalementSuiviResponse;
import com.commune.app.signalement.service.SignalementService;
import com.commune.app.signalement.service.SignalementSuiviService;
import com.commune.app.socle.security.CustomUserDetails;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/signalements")
public class SignalementController {

    private final SignalementService signalementService;
    private final SignalementSuiviService signalementSuiviService;

    public SignalementController(
            SignalementService signalementService,
            SignalementSuiviService signalementSuiviService) {
        this.signalementService = signalementService;
        this.signalementSuiviService = signalementSuiviService;
    }

    @GetMapping("/personnes")
    public ResponseEntity<List<PersonneResponse>> rechercherPersonnes(
            @RequestParam String recherche) {
        return ResponseEntity.ok(signalementService.rechercherPersonnes(recherche));
    }

    // Intégration : exposition de la recherche et des filtres des signalements.
    @GetMapping
    public ResponseEntity<List<SignalementResponse>> rechercherSignalements(
            @RequestParam(required = false) String recherche,
            @RequestParam(required = false) String idStatut,
            @RequestParam(required = false) String idFkt,
            @RequestParam(required = false) String idTypeSignalement,
            @RequestParam(required = false) String idUrgence,
            @RequestParam(required = false) String idCanal,
            @RequestParam(required = false) LocalDate dateReceptionDebut,
            @RequestParam(required = false) LocalDate dateReceptionFin,
            @AuthenticationPrincipal CustomUserDetails utilisateur) {
        return ResponseEntity.ok(signalementService.rechercherSignalements(
                recherche,
                idStatut,
                idFkt,
                idTypeSignalement,
                idUrgence,
                idCanal,
                dateReceptionDebut,
                dateReceptionFin,
                utilisateur.getUtilisateur().getIdService()));
    }

    @PostMapping
    public ResponseEntity<SignalementResponse> creerSignalement(
            @RequestBody SignalementRequest requete,
            @AuthenticationPrincipal CustomUserDetails utilisateur) {
        return ResponseEntity.ok(signalementService.creerSignalement(
                requete,
                utilisateur.getUtilisateur().getIdUtilisateur(),
                utilisateur.getUtilisateur().getIdService()));
    }

    // Intégration : exposition de la consultation d'un signalement.
    @GetMapping("/{idSignalement}")
    public ResponseEntity<SignalementResponse> consulterSignalement(
            @PathVariable String idSignalement,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return ResponseEntity.ok(signalementService.consulterSignalement(
                idSignalement,
                customUserDetails.getUtilisateur().getIdService()));
    }

    // Intégration : exposition de l'historique du signalement.
    @GetMapping("/{idSignalement}/suivi")
    public ResponseEntity<List<SignalementSuiviResponse>> listerSuivi(
            @PathVariable String idSignalement,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return ResponseEntity.ok(signalementSuiviService.listerSuivi(
                idSignalement,
                customUserDetails.getUtilisateur().getIdService()));
    }

    // Intégration : exposition de la qualification (PUT : on pose les valeurs,
    // idempotent).
    @PutMapping("/{idSignalement}/qualification")
    public ResponseEntity<Void> qualifierSignalement(
            @PathVariable String idSignalement,
            @RequestBody QualificationRequest requete,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        signalementService.qualifierSignalement(
                idSignalement,
                requete,
                customUserDetails.getUtilisateur().getIdUtilisateur(),
                customUserDetails.getUtilisateur().getIdService());
        return ResponseEntity.noContent().build();
    }
}
