package com.commune.app.socle.entity;

import com.commune.app.commun.Desactivable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Métier : représente exactement la table TYPE_SIGNALEMENT.
@Entity
@Table(name = "TYPE_SIGNALEMENT")
public class TypeSignalement extends Desactivable {

    @Id
    @Column(name = "id_type_signalement", length = 20)
    private String idTypeSignalement;

    @Column(name = "libelle", nullable = false, length = 100)
    private String libelle;

    @Column(name = "libelle_mg", length = 100)
    private String libelleMg;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_service", referencedColumnName = "id_service", nullable = false)
    private ServiceCommunal service;

    protected TypeSignalement() {
    }

    public TypeSignalement(String idTypeSignalement, String libelle, String libelleMg, ServiceCommunal service) {
        this.idTypeSignalement = idTypeSignalement;
        this.libelle = libelle;
        this.libelleMg = libelleMg;
        this.service = service;
    }

    public String getIdTypeSignalement() {
        return idTypeSignalement;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getLibelleMg() {
        return libelleMg;
    }

    public ServiceCommunal getService() {
        return service;
    }
}