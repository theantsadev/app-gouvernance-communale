package com.commune.app.socle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

// Métier : représente exactement la table VISA (liée à n'importe quel objet par type_objet et id_objet).
@Entity
@Table(name = "VISA")
public class Visa {

    @Id
    @Column(name = "id_visa", length = 20)
    private String idVisa;

    @Column(name = "type_objet", nullable = false, length = 30)
    private String typeObjet;

    @Column(name = "id_objet", nullable = false, length = 20)
    private String idObjet;

    @Column(name = "type_visa", nullable = false, length = 50)
    private String typeVisa;

    @Column(name = "signataire_nom", nullable = false, columnDefinition = "TEXT")
    private String signataireNom;

    @Column(name = "signataire_fonction", length = 100)
    private String signataireFonction;

    @Column(name = "date_visa", nullable = false)
    private LocalDateTime dateVisa;

    @Column(name = "mode", nullable = false, length = 20)
    private String mode;

    @Column(name = "id_enregistre_par", nullable = false, length = 20)
    private String idEnregistrePar;

    protected Visa() {
    }

    public Visa(
            String idVisa,
            String typeObjet,
            String idObjet,
            String typeVisa,
            String signataireNom,
            String signataireFonction,
            LocalDateTime dateVisa,
            String mode,
            String idEnregistrePar) {
        this.idVisa = idVisa;
        this.typeObjet = typeObjet;
        this.idObjet = idObjet;
        this.typeVisa = typeVisa;
        this.signataireNom = signataireNom;
        this.signataireFonction = signataireFonction;
        this.dateVisa = dateVisa;
        this.mode = mode;
        this.idEnregistrePar = idEnregistrePar;
    }

    public String getIdVisa() {
        return idVisa;
    }

    public String getTypeObjet() {
        return typeObjet;
    }

    public String getIdObjet() {
        return idObjet;
    }

    public String getTypeVisa() {
        return typeVisa;
    }

    public String getSignataireNom() {
        return signataireNom;
    }

    public String getSignataireFonction() {
        return signataireFonction;
    }

    public LocalDateTime getDateVisa() {
        return dateVisa;
    }

    public String getMode() {
        return mode;
    }

    public String getIdEnregistrePar() {
        return idEnregistrePar;
    }
}