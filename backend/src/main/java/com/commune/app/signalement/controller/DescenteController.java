package com.commune.app.signalement.controller;

import com.commune.app.signalement.dto.DescenteRequest;
import com.commune.app.signalement.dto.DescenteResponse;
import com.commune.app.signalement.dto.OrdreMissionDescenteResponse;
import com.commune.app.signalement.service.DescenteService;
import com.commune.app.socle.security.CustomUserDetails;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/descentes")
public class DescenteController {

    private final DescenteService descenteService;

    public DescenteController(DescenteService descenteService) {
        this.descenteService = descenteService;
    }

    // Intégration : exposition de l'enregistrement d'une descente.
    @PostMapping
    public ResponseEntity<DescenteResponse> enregistrerDescente(
            @RequestBody DescenteRequest requete,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return ResponseEntity.ok(descenteService.enregistrerDescente(
                requete,
                customUserDetails.getUtilisateur().getIdUtilisateur()));
    }

    // Intégration : exposition des ordres visés proposés pour une descente.
    @GetMapping("/ordres-mission-vises")
    public ResponseEntity<List<OrdreMissionDescenteResponse>> listerOrdresMissionVises() {
        return ResponseEntity.ok(descenteService.listerOrdresMissionVises());
    }
}
