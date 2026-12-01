package com.commune.app.socle.entity;

import com.commune.app.commun.Desactivable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

// Métier : représente la table PIECE_JOINTE (le lien avec une pièce requise du permis viendra avec ce module).
@Entity
@Table(name = "PIECE_JOINTE")
public class PieceJointe extends Desactivable {

    @Id
    @Column(name = "id_piece_jointe", length = 20)
    private String idPieceJointe;

    @Column(name = "type_objet", nullable = false, length = 30)
    private String typeObjet;

    @Column(name = "id_objet", nullable = false, length = 20)
    private String idObjet;

    @Column(name = "categorie", nullable = false, length = 40)
    private String categorie;

    @Column(name = "nom_stocke", nullable = false, columnDefinition = "TEXT")
    private String nomStocke;

    @Column(name = "nom_original", nullable = false, columnDefinition = "TEXT")
    private String nomOriginal;

    @Column(name = "chemin", nullable = false, columnDefinition = "TEXT")
    private String chemin;

    @Column(name = "type_mime", length = 100)
    private String typeMime;

    @Column(name = "taille")
    private Integer taille;

    @Column(name = "date_ajout", nullable = false)
    private LocalDateTime dateAjout = LocalDateTime.now();

    @Column(name = "id_auteur", nullable = false, length = 20)
    private String idAuteur;

    protected PieceJointe() {
    }

    public PieceJointe(
            String idPieceJointe,
            String typeObjet,
            String idObjet,
            String categorie,
            String nomStocke,
            String nomOriginal,
            String chemin,
            String typeMime,
            int taille,
            String idAuteur) {
        this.idPieceJointe = idPieceJointe;
        this.typeObjet = typeObjet;
        this.idObjet = idObjet;
        this.categorie = categorie;
        this.nomStocke = nomStocke;
        this.nomOriginal = nomOriginal;
        this.chemin = chemin;
        this.typeMime = typeMime;
        this.taille = taille;
        this.idAuteur = idAuteur;
    }

    public String getIdPieceJointe() {
        return idPieceJointe;
    }

    public String getTypeObjet() {
        return typeObjet;
    }

    public String getIdObjet() {
        return idObjet;
    }

    public String getCategorie() {
        return categorie;
    }

    public String getNomStocke() {
        return nomStocke;
    }

    public String getNomOriginal() {
        return nomOriginal;
    }

    public String getChemin() {
        return chemin;
    }

    public String getTypeMime() {
        return typeMime;
    }

    public Integer getTaille() {
        return taille;
    }

    public LocalDateTime getDateAjout() {
        return dateAjout;
    }

    public String getIdAuteur() {
        return idAuteur;
    }
}