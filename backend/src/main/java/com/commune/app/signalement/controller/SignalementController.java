package com.commune.app.signalement.controller;

import com.commune.app.signalement.dto.PersonneResponse;
import com.commune.app.signalement.dto.SignalementRequest;
import com.commune.app.signalement.dto.SignalementResponse;
import com.commune.app.signalement.service.SignalementService;
import com.commune.app.socle.security.CustomUserDetails;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/signalement")
public class SignalementController {

    private final SignalementService signalementService;

    public SignalementController(SignalementService signalementService) {
        this.signalementService = signalementService;
    }

    @GetMapping("/personnes")
    @PreAuthorize("hasAuthority('voir:coordonnees_personne')")
    public ResponseEntity<List<PersonneResponse>> rechercherPersonnes(
            @RequestParam String recherche) {
        return ResponseEntity.ok(signalementService.rechercherPersonnes(recherche));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('creer:signalement')")
    public ResponseEntity<SignalementResponse> creerSignalement(
            @RequestBody SignalementRequest requete,
            @AuthenticationPrincipal CustomUserDetails utilisateur) {
        return ResponseEntity.ok(signalementService.creerSignalement(
                requete,
                utilisateur.getUtilisateur().getIdUtilisateur(),
                utilisateur.getUtilisateur().getIdService()));
    }
}
