package com.commune.app.socle.entity;

import com.commune.app.commun.Desactivable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Métier : représente exactement la table URGENCE (niveau 1 = le moins urgent).
@Entity
@Table(name = "URGENCE")
public class Urgence extends Desactivable {

    @Id
    @Column(name = "id_urgence", length = 20)
    private String idUrgence;

    @Column(name = "niveau", nullable = false)
    private int niveau;

    @Column(name = "libelle", nullable = false, length = 100)
    private String libelle;

    @Column(name = "libelle_mg", length = 100)
    private String libelleMg;

    protected Urgence() {
    }

    public String getIdUrgence() {
        return idUrgence;
    }

    public int getNiveau() {
        return niveau;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getLibelleMg() {
        return libelleMg;
    }
}