package com.commune.app.socle.controller;

import com.commune.app.socle.dto.VisaRequest;
import com.commune.app.socle.dto.VisaResponse;
import com.commune.app.socle.security.CustomUserDetails;
import com.commune.app.socle.service.VisaService;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/socle/visas")
public class VisaController {

    private final VisaService visaService;

    public VisaController(VisaService visaService) {
        this.visaService = visaService;
    }

    // Intégration : exposition de l'enregistrement d'un visa (multipart, scan papier facultatif).
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VisaResponse> enregistrerVisa(
            @RequestParam(required = false) String typeVisa,
            @RequestParam(required = false) String idObjet,
            @RequestParam(required = false) String signataireNom,
            @RequestParam(required = false) String signataireFonction,
            @RequestParam(required = false) String dateVisa,
            @RequestParam(required = false) String mode,
            @RequestParam(value = "fichier", required = false) MultipartFile fichier,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        VisaRequest requete = new VisaRequest(typeVisa, idObjet, signataireNom, signataireFonction, dateVisa, mode);
        return ResponseEntity.ok(visaService.enregistrerVisa(
                requete,
                fichier,
                customUserDetails.getUtilisateur().getIdUtilisateur()));
    }

    // Intégration : exposition de la liste des visas d'un objet.
    @GetMapping
    public ResponseEntity<List<VisaResponse>> listerVisas(
            @RequestParam String typeObjet,
            @RequestParam String idObjet) {
        return ResponseEntity.ok(visaService.listerVisas(typeObjet, idObjet));
    }
}