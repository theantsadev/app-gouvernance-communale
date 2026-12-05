package com.commune.app.signalement.dto;

import com.commune.app.signalement.entity.DevisLigne;

import java.math.BigDecimal;

// Métier : ligne de devis retournée par l'API.
public record DevisLigneResponse(
        String idDevisLigne,
        String designation,
        String unite,
        BigDecimal quantite,
        BigDecimal prixUnitaire,
        BigDecimal montant) {

    public static DevisLigneResponse fromEntity(DevisLigne ligne) {
        return new DevisLigneResponse(
                ligne.getIdDevisLigne(),
                ligne.getDesignation(),
                ligne.getUnite(),
                ligne.getQuantite(),
                ligne.getPrixUnitaire(),
                ligne.getMontant());
    }
}