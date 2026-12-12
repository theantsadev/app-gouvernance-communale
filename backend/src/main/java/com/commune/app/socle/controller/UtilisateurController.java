package com.commune.app.socle.controller;

import com.commune.app.socle.dto.MotDePasseTemporaireResponse;
import com.commune.app.socle.dto.UtilisateurListeResponse;
import com.commune.app.socle.dto.UtilisateurRequest;
import com.commune.app.socle.dto.UtilisateurResponse;
import com.commune.app.socle.security.CustomUserDetails;
import com.commune.app.socle.service.UtilisateurService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/socle/utilisateurs")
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

    // Intégration : exposition de la liste des comptes.
    @GetMapping
    public ResponseEntity<List<UtilisateurListeResponse>> listerUtilisateurs() {
        return ResponseEntity.ok(utilisateurService.listerUtilisateurs());
    }

    // Intégration : exposition de la désactivation d'un compte.
    @PatchMapping("/{idUtilisateur}/desactivation")
    public ResponseEntity<Void> desactiverUtilisateur(
            @PathVariable String idUtilisateur,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        utilisateurService.desactiverUtilisateur(
                idUtilisateur,
                customUserDetails.getUtilisateur().getIdUtilisateur());
        return ResponseEntity.noContent().build();
    }

    // Intégration : exposition de la réinitialisation du mot de passe.
    @PostMapping("/{idUtilisateur}/reinitialisation-mot-de-passe")
    public ResponseEntity<MotDePasseTemporaireResponse> reinitialiserMotDePasse(
            @PathVariable String idUtilisateur) {
        String motDePasseTemporaire = utilisateurService.reinitialiserMotDePasse(idUtilisateur);
        return ResponseEntity.ok(new MotDePasseTemporaireResponse(motDePasseTemporaire));
    }
}
