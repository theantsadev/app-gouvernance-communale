package com.commune.app.socle.entity;

import com.commune.app.commun.Desactivable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Métier : représente exactement la table SERVICE.
@Entity
@Table(name = "SERVICE")
public class ServiceCommunal extends Desactivable {

    @Id
    @Column(name = "id_service", length = 20)
    private String idService;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "libelle_mg", length = 100)
    private String libelleMg;

    protected ServiceCommunal() {
    }

    public ServiceCommunal(String idService, String nom, String libelleMg) {
        this.idService = idService;
        this.nom = nom;
        this.libelleMg = libelleMg;
    }

    public String getIdService() {
        return idService;
    }

    public String getNom() {
        return nom;
    }

    public String getLibelleMg() {
        return libelleMg;
    }
}