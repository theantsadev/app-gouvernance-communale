package com.commune.app.socle.entity;

import com.commune.app.commun.Desactivable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Métier : représente exactement la table STATUT (id = type_objet + '_' + code, ex. SIGNALEMENT_10).
@Entity
@Table(name = "STATUT")
public class Statut extends Desactivable {

    @Id
    @Column(name = "id_statut", length = 20)
    private String idStatut;

    @Column(name = "type_objet", nullable = false, length = 30)
    private String typeObjet;

    @Column(name = "code", nullable = false)
    private int code;

    @Column(name = "libelle", nullable = false, length = 100)
    private String libelle;

    @Column(name = "libelle_mg", length = 100)
    private String libelleMg;

    // faux = l'objet qui porte ce statut est verrouillé
    @Column(name = "modifiable", nullable = false)
    private boolean modifiable;

    protected Statut() {
    }

    public Statut(String typeObjet, int code, String libelle, String libelleMg, boolean modifiable) {
        this.idStatut = typeObjet + "_" + code;
        this.typeObjet = typeObjet;
        this.code = code;
        this.libelle = libelle;
        this.libelleMg = libelleMg;
        this.modifiable = modifiable;
    }

    public String getIdStatut() {
        return idStatut;
    }

    public String getTypeObjet() {
        return typeObjet;
    }

    public int getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getLibelleMg() {
        return libelleMg;
    }

    public boolean isModifiable() {
        return modifiable;
    }
}