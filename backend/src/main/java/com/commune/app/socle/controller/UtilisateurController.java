package com.commune.app.socle.controller;

import com.commune.app.socle.dto.UtilisateurRequest;
import com.commune.app.socle.dto.UtilisateurResponse;
import com.commune.app.socle.security.CustomUserDetails;
import com.commune.app.socle.service.UtilisateurService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/socle/utilisateur")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    // Intégration : retourne l'utilisateur provenant du SecurityContext.
    @GetMapping("/current")
    public ResponseEntity<UtilisateurResponse> utilisateurConnecte(
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        UtilisateurResponse utilisateurLib = UtilisateurResponse.fromEntity(customUserDetails.getUtilisateur());
        return ResponseEntity.ok(utilisateurLib);
    }

    // Intégration: exposition de la fonction pour creer un utilisateur
    @PostMapping
    public ResponseEntity<UtilisateurResponse> creerUtilisateur(@RequestBody UtilisateurRequest requete) {
        UtilisateurResponse utilisateurCree = utilisateurService.creerUtilisateur(requete);
        return ResponseEntity.ok(utilisateurCree);
    }
}
