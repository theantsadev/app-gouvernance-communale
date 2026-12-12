package com.commune.app.socle.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.commune.app.socle.dto.ClotureRequest;
import com.commune.app.socle.dto.ClotureResponse;
import com.commune.app.socle.dto.PlanificationRequest;
import com.commune.app.socle.dto.PlanificationResponse;
import com.commune.app.socle.security.CustomUserDetails;
import com.commune.app.socle.service.InterventionService;

@RestController
@RequestMapping("api/socle/interventions")
public class InterventionController {
    private final InterventionService svc;

    public InterventionController(InterventionService svc) {
        this.svc = svc;
    }

    @PostMapping
    public PlanificationResponse creerPlanification(@RequestBody PlanificationRequest requete,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return svc.creerPlanification(requete,
                customUserDetails.getUtilisateur().getIdUtilisateur(),
                customUserDetails.getUtilisateur().getIdService());
    }

    // Intégration : exposition de la clôture d'une intervention.
    @PostMapping("/{idIntervention}/cloture")
    public ClotureResponse cloturerIntervention(@PathVariable String idIntervention,
            @RequestBody ClotureRequest requete,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return svc.cloturerIntervention(idIntervention, requete,
                customUserDetails.getUtilisateur().getIdUtilisateur(),
                customUserDetails.getUtilisateur().getIdService());
    }

}
