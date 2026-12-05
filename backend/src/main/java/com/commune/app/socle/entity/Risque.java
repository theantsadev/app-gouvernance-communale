package com.commune.app.socle.entity;

import com.commune.app.commun.Desactivable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

// Métier : représente exactement la table RISQUE.
@Entity
@Table(name = "RISQUE")
public class Risque extends Desactivable {

    @Id
    @Column(name = "id_risque", length = 20)
    private String idRisque;

    @Column(name = "libelle", nullable = false, length = 100)
    private String libelle;

    @Column(name = "libelle_mg", length = 100)
    private String libelleMg;

    protected Risque() {
    }

    public String getIdRisque() {
        return idRisque;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getLibelleMg() {
        return libelleMg;
    }

    // Les comparaisons passent par les getters : un proxy Hibernate a ses champs à null.
    @Override
    public boolean equals(Object autre) {
        return autre instanceof Risque risque && Objects.equals(getIdRisque(), risque.getIdRisque());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getIdRisque());
    }
}