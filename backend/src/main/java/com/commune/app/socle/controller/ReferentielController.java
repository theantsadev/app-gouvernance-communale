package com.commune.app.socle.controller;

import com.commune.app.socle.dto.OptionResponse;
import com.commune.app.socle.service.ReferentielService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/socle")
public class ReferentielController {

    private final ReferentielService referentielService;

    public ReferentielController(ReferentielService referentielService) {
        this.referentielService = referentielService;
    }

    // Intégration : exposition des services actifs.
    @GetMapping("/service")
    public ResponseEntity<List<OptionResponse>> listerServices() {
        return ResponseEntity.ok(referentielService.listerServices());
    }

    // Intégration : exposition des FKT actifs.
    @GetMapping("/fkt")
    public ResponseEntity<List<OptionResponse>> listerFkt() {
        return ResponseEntity.ok(referentielService.listerFkt());
    }

    // Intégration : exposition des canaux actifs.
    @GetMapping("/canal")
    @PreAuthorize("hasAuthority('voir:signalement')")
    public ResponseEntity<List<OptionResponse>> listerCanaux() {
        return ResponseEntity.ok(referentielService.listerCanaux());
    }
}