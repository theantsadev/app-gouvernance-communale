package com.commune.app.signalement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "SIGNALEMENT")
public class Signalement {

    @Id
    @Column(name = "id_signalement", length = 20)
    private String idSignalement;

    @Column(name = "objet")
    private String objet;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "quartier", length = 50)
    private String quartier;

    @Column(name = "lot")
    private String lot;

    @Column(name = "date_lettre")
    private LocalDate dateLettre;

    @Column(name = "date_reception", nullable = false)
    private LocalDate dateReception;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification", nullable = false)
    private LocalDateTime dateModification;

    @Column(name = "id_statut", nullable = false, length = 20)
    private String idStatut;

    @Column(name = "id_fkt", nullable = false, length = 20)
    private String idFkt;

    @Column(name = "id_service", nullable = false, length = 20)
    private String idService;

    @Column(name = "id_urgence", length = 20)
    private String idUrgence;

    @Column(name = "id_type_signalement", length = 20)
    private String idTypeSignalement;

    @Column(name = "id_canal", nullable = false, length = 20)
    private String idCanal;

    @Column(name = "id_utilisateur", nullable = false, length = 20)
    private String idUtilisateur;

    protected Signalement() {
    }

    public Signalement(
            String idSignalement,
            String objet,
            String description,
            String quartier,
            String lot,
            LocalDate dateLettre,
            LocalDate dateReception,
            LocalDateTime dateCreation,
            String idStatut,
            String idFkt,
            String idService,
            String idCanal,
            String idUtilisateur) {
        this.idSignalement = idSignalement;
        this.objet = objet;
        this.description = description;
        this.quartier = quartier;
        this.lot = lot;
        this.dateLettre = dateLettre;
        this.dateReception = dateReception;
        this.dateCreation = dateCreation;
        this.dateModification = dateCreation;
        this.idStatut = idStatut;
        this.idFkt = idFkt;
        this.idService = idService;
        this.idCanal = idCanal;
        this.idUtilisateur = idUtilisateur;
    }

    public String getIdSignalement() {
        return idSignalement;
    }

    public String getObjet() {
        return objet;
    }

    public String getDescription() {
        return description;
    }

    public String getQuartier() {
        return quartier;
    }

    public String getLot() {
        return lot;
    }

    public LocalDate getDateLettre() {
        return dateLettre;
    }

    public LocalDate getDateReception() {
        return dateReception;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public String getIdStatut() {
        return idStatut;
    }

    public String getIdFkt() {
        return idFkt;
    }

    public String getIdService() {
        return idService;
    }

    public String getIdCanal() {
        return idCanal;
    }

    public String getIdUtilisateur() {
        return idUtilisateur;
    }
}
