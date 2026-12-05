package com.commune.app.signalement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;

// Métier : représente la table DEVIS_LIGNE (la clé étrangère id_devis est portée par Devis).
@Entity
@Table(name = "DEVIS_LIGNE")
public class DevisLigne {

    @Id
    @Column(name = "id_devis_ligne", length = 20)
    private String idDevisLigne;

    @Column(name = "designation", nullable = false, length = 255)
    private String designation;

    @Column(name = "quantite", nullable = false, precision = 12, scale = 2)
    private BigDecimal quantite;

    @Column(name = "unite", nullable = false, length = 50)
    private String unite;

    @Column(name = "prix_unitaire", precision = 14, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(name = "montant", precision = 14, scale = 2)
    private BigDecimal montant;

    protected DevisLigne() {
    }

    public DevisLigne(
            String idDevisLigne,
            String designation,
            BigDecimal quantite,
            String unite,
            BigDecimal prixUnitaire) {
        this.idDevisLigne = idDevisLigne;
        this.designation = designation;
        this.quantite = quantite;
        this.unite = unite;
        this.prixUnitaire = prixUnitaire;
        // Métier : montant = quantité × prix unitaire, arrondi à 2 décimales
        this.montant = quantite.multiply(prixUnitaire).setScale(2, RoundingMode.HALF_UP);
    }

    public String getIdDevisLigne() {
        return idDevisLigne;
    }

    public String getDesignation() {
        return designation;
    }

    public BigDecimal getQuantite() {
        return quantite;
    }

    public String getUnite() {
        return unite;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public BigDecimal getMontant() {
        return montant;
    }
}