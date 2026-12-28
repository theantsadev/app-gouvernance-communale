package com.commune.app.socle.controller;

import com.commune.app.socle.dto.FichierTelecharge;
import com.commune.app.socle.dto.PieceJointeResponse;
import com.commune.app.socle.security.CustomUserDetails;
import com.commune.app.socle.service.PieceJointeService;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/socle/pieces-jointes")
public class PieceJointeController {

    private final PieceJointeService pieceJointeService;

    public PieceJointeController(PieceJointeService pieceJointeService) {
        this.pieceJointeService = pieceJointeService;
    }

    // Intégration : exposition de la liste des pièces d'un objet.
    @GetMapping
    public ResponseEntity<List<PieceJointeResponse>> listerPiecesJointes(
            @RequestParam String typeObjet,
            @RequestParam String idObjet) {
        return ResponseEntity.ok(pieceJointeService.listerPiecesJointes(typeObjet, idObjet));
    }

    // Intégration : exposition de l'ajout d'une pièce (multipart).
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PieceJointeResponse> ajouterPieceJointe(
            @RequestParam String typeObjet,
            @RequestParam String idObjet,
            @RequestParam String categorie,
            @RequestParam("fichier") MultipartFile fichier,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return ResponseEntity.ok(pieceJointeService.ajouterPieceJointe(
                typeObjet,
                idObjet,
                categorie,
                fichier,
                customUserDetails.getUtilisateur().getIdUtilisateur()));
    }

    // Intégration : exposition du téléchargement (authentifié, jamais un dossier public).
    @GetMapping("/{idPieceJointe}/fichier")
    public ResponseEntity<Resource> telechargerPieceJointe(@PathVariable String idPieceJointe) {
        FichierTelecharge fichier = pieceJointeService.telechargerPieceJointe(idPieceJointe);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(fichier.typeMime()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(fichier.nomOriginal(), StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .body(fichier.contenu());
    }

    // Intégration : exposition du retrait d'une pièce.
    @PatchMapping("/{idPieceJointe}/desactivation")
    public ResponseEntity<Void> retirerPieceJointe(@PathVariable String idPieceJointe) {
        pieceJointeService.retirerPieceJointe(idPieceJointe);
        return ResponseEntity.noContent().build();
    }
}