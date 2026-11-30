package com.commune.app.socle.entity;

import com.commune.app.commun.Desactivable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Métier : représente la table FKT (la limite géographique est ajoutée avec le module SIG).
@Entity
@Table(name = "FKT")
public class Fkt extends Desactivable {

    @Id
    @Column(name = "id_fkt", length = 20)
    private String idFkt;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    protected Fkt() {
    }

    public Fkt(String idFkt, String nom) {
        this.idFkt = idFkt;
        this.nom = nom;
    }

    public String getIdFkt() {
        return idFkt;
    }

    public String getNom() {
        return nom;
    }
}