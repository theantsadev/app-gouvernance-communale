package com.commune.app.commun;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

// Métier : porte l'état actif d'un référentiel (désactivation au lieu de suppression).
@MappedSuperclass
public abstract class Desactivable {

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    public boolean isActif() {
        return actif;
    }

    public void activer() {
        this.actif = true;
    }

    public void desactiver() {
        this.actif = false;
    }
}