package com.commune.app.socle.controller;

import com.commune.app.socle.dto.OptionResponse;
import com.commune.app.socle.service.ReferentielService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    public ResponseEntity<List<OptionResponse>> listerCanaux() {
        return ResponseEntity.ok(referentielService.listerCanaux());
    }

    // Intégration : exposition des types actifs, éventuellement limités à un service.
    @GetMapping("/type-signalement")
    public ResponseEntity<List<OptionResponse>> listerTypesSignalement(
            @RequestParam(required = false) String idService) {
        return ResponseEntity.ok(referentielService.listerTypesSignalement(idService));
    }

    // Intégration : exposition des urgences actives.
    @GetMapping("/urgence")
    public ResponseEntity<List<OptionResponse>> listerUrgences() {
        return ResponseEntity.ok(referentielService.listerUrgences());
    }

    // Intégration : exposition des risques actifs.
    @GetMapping("/risque")
    public ResponseEntity<List<OptionResponse>> listerRisques() {
        return ResponseEntity.ok(referentielService.listerRisques());
    }

    // Intégration : exposition des statuts actifs d'un type d'objet.
    @GetMapping("/statut")
    public ResponseEntity<List<OptionResponse>> listerStatuts(@RequestParam String typeObjet) {
        return ResponseEntity.ok(referentielService.listerStatuts(typeObjet));
    }
}