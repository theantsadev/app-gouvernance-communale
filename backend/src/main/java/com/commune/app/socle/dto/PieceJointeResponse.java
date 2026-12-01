package com.commune.app.socle.dto;

import com.commune.app.socle.entity.PieceJointe;

import java.time.LocalDateTime;

// Métier : informations d'une pièce jointe affichées dans la liste (jamais le chemin du disque).
public record PieceJointeResponse(
        String idPieceJointe,
        String typeObjet,
        String idObjet,
        String categorie,
        String nomOriginal,
        String typeMime,
        Integer taille,
        LocalDateTime dateAjout,
        String idAuteur) {

    public static PieceJointeResponse fromEntity(PieceJointe piece) {
        return new PieceJointeResponse(
                piece.getIdPieceJointe(),
                piece.getTypeObjet(),
                piece.getIdObjet(),
                piece.getCategorie(),
                piece.getNomOriginal(),
                piece.getTypeMime(),
                piece.getTaille(),
                piece.getDateAjout(),
                piece.getIdAuteur());
    }
}