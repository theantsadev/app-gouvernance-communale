package com.commune.app.socle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "PERSONNE")
public class Personne {

    @Id
    @Column(name = "id_personne", length = 20)
    private String idPersonne;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "prenom", length = 100)
    private String prenom;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "adresse", length = 255)
    private String adresse;

    @Column(name = "lot", length = 150)
    private String lot;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "id_fkt", length = 20)
    private String idFkt;

    protected Personne() {
    }

    public Personne(
            String idPersonne,
            String nom,
            String prenom,
            String telephone) {
        this.idPersonne = idPersonne;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.type = "PERSONNE";
    }

    public String getIdPersonne() {
        return idPersonne;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getTelephone() {
        return telephone;
    }
}
