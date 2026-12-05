package com.commune.app.signalement.controller;

import com.commune.app.signalement.dto.DevisRequest;
import com.commune.app.signalement.dto.DevisResponse;
import com.commune.app.signalement.service.DevisService;
import com.commune.app.socle.security.CustomUserDetails;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/signalement/devis")
public class DevisController {

    private final DevisService devisService;

    public DevisController(DevisService devisService) {
        this.devisService = devisService;
    }

    // Intégration : exposition de l'établissement d'un devis.
    @PostMapping
    public ResponseEntity<DevisResponse> etablirDevis(
            @RequestBody DevisRequest requete,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return ResponseEntity.ok(devisService.etablirDevis(
                requete,
                customUserDetails.getUtilisateur().getIdUtilisateur(),
                customUserDetails.getUtilisateur().getIdService()));
    }

    // Intégration : exposition de la consultation d'un devis.
    @GetMapping("/{idDevis}")
    public ResponseEntity<DevisResponse> consulterDevis(
            @PathVariable String idDevis,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return ResponseEntity.ok(devisService.consulterDevis(
                idDevis,
                customUserDetails.getUtilisateur().getIdService()));
    }

    // Intégration : exposition de la liste des devis d'un signalement.
    @GetMapping
    public ResponseEntity<List<DevisResponse>> listerDevis(
            @RequestParam String idSignalement,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return ResponseEntity.ok(devisService.listerDevis(
                idSignalement,
                customUserDetails.getUtilisateur().getIdService()));
    }
}