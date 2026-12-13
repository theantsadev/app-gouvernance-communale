package com.commune.app.socle.controller;

import com.commune.app.socle.dto.DescenteRequest;
import com.commune.app.socle.dto.DescenteResponse;
import com.commune.app.socle.service.DescenteService;
import com.commune.app.socle.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/socle/descentes")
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
                customUserDetails.getUtilisateur().getIdUtilisateur(),
                customUserDetails.getUtilisateur().getIdService()));
    }

    // Intégration : exposition de la consultation d'une descente.
    @GetMapping("/{idDescente}")
    public ResponseEntity<DescenteResponse> consulterDescente(@PathVariable String idDescente) {
        return ResponseEntity.ok(descenteService.consulterDescente(idDescente));
    }

    // Intégration : exposition de la liste des descentes d'un ordre de mission.
    @GetMapping
    public ResponseEntity<List<DescenteResponse>> listerDescentes(
            @RequestParam String idOrdreMission) {
        return ResponseEntity.ok(descenteService.listerDescentes(idOrdreMission));
    }
}
