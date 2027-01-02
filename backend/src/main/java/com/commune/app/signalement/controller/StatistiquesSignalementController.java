package com.commune.app.signalement.controller;

import com.commune.app.signalement.dto.StatistiquesSignalementResponse;
import com.commune.app.signalement.service.StatistiquesSignalementService;
import com.commune.app.socle.security.CustomUserDetails;
import java.time.LocalDate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistiques")
public class StatistiquesSignalementController {

    private final StatistiquesSignalementService statistiquesSignalementService;

    public StatistiquesSignalementController(
            StatistiquesSignalementService statistiquesSignalementService) {
        this.statistiquesSignalementService = statistiquesSignalementService;
    }

    @GetMapping("/signalements")
    @PreAuthorize("hasAuthority('voir:statistique')")
    public ResponseEntity<StatistiquesSignalementResponse> consulterStatistiquesSignalements(
            @RequestParam(required = false) LocalDate dateReceptionDebut,
            @RequestParam(required = false) LocalDate dateReceptionFin,
            @RequestParam(required = false) String idFkt,
            @RequestParam(required = false) String idTypeSignalement,
            @RequestParam(required = false) String idStatut,
            @AuthenticationPrincipal CustomUserDetails utilisateur) {
        return ResponseEntity.ok(statistiquesSignalementService.calculer(
                dateReceptionDebut,
                dateReceptionFin,
                idFkt,
                idTypeSignalement,
                idStatut,
                utilisateur.getUtilisateur().getIdService()));
    }
}
