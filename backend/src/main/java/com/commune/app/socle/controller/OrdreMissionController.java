package com.commune.app.socle.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.commune.app.socle.dto.OrdreMissionRequest;
import com.commune.app.socle.dto.OrdreMissionResponse;
import com.commune.app.socle.security.CustomUserDetails;
import com.commune.app.socle.service.OrdreMissionService;

@RestController
@RequestMapping("api/socle/ordres-mission")
public class OrdreMissionController {

    private final OrdreMissionService ordreMissionService;

    public OrdreMissionController(OrdreMissionService ordreMissionService) {
        this.ordreMissionService = ordreMissionService;
    }

    // Intégration : exposition de l'établissement d'un ordre de mission.
    @PostMapping
    public OrdreMissionResponse etablirOrdreMission(
            @RequestBody OrdreMissionRequest requete,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return ordreMissionService.etablirOrdreMission(
                requete,
                customUserDetails.getUtilisateur().getIdUtilisateur(),
                customUserDetails.getUtilisateur().getIdService());
    }

    // Intégration : exposition de la consultation d'un ordre de mission.
    @GetMapping("/{idOrdreMission}")
    public OrdreMissionResponse consulterOrdreMission(@PathVariable String idOrdreMission) {
        return ordreMissionService.consulterOrdreMission(idOrdreMission);
    }

    // Intégration : exposition de la liste des ordres de mission d'une intervention.
    @GetMapping
    public List<OrdreMissionResponse> listerOrdresMission(@RequestParam String idIntervention) {
        return ordreMissionService.listerOrdresMission(idIntervention);
    }
}
