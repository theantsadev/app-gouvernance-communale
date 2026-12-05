package com.commune.app.signalement.dto;

import com.commune.app.commun.AuthException;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Métier : une ligne saisie du devis. Le montant n'est pas envoyé : le back le calcule.
public record DevisLigneRequest(
        String designation,
        String unite,
        BigDecimal quantite,
        BigDecimal prixUnitaire) {

    private static final BigDecimal QUANTITE_MAX = new BigDecimal("9999999999.99");
    private static final BigDecimal MONTANT_MAX = new BigDecimal("999999999999.99");

    // Métier : contrôle unitaire de la ligne (numero = position affichée dans le message).
    public void valider(int numero) {
        String prefixe = "Ligne " + numero + " : ";
        if (designation == null || designation.isBlank()) {
            throw AuthException.formulaire(prefixe + "la désignation est obligatoire.", "lignes");
        }
        if (designation.trim().length() > 255) {
            throw AuthException.formulaire(prefixe + "la désignation ne doit pas dépasser 255 caractères.", "lignes");
        }
        if (unite == null || unite.isBlank()) {
            throw AuthException.formulaire(prefixe + "l'unité est obligatoire.", "lignes");
        }
        if (unite.trim().length() > 50) {
            throw AuthException.formulaire(prefixe + "l'unité ne doit pas dépasser 50 caractères.", "lignes");
        }
        if (quantite == null || quantite.signum() <= 0) {
            throw AuthException.formulaire(prefixe + "la quantité doit être supérieure à 0.", "lignes");
        }
        if (quantite.stripTrailingZeros().scale() > 2 || quantite.compareTo(QUANTITE_MAX) > 0) {
            throw AuthException.formulaire(prefixe + "la quantité est trop grande ou a plus de 2 décimales.", "lignes");
        }
        if (prixUnitaire == null || prixUnitaire.signum() < 0) {
            throw AuthException.formulaire(prefixe + "le prix unitaire est obligatoire et ne peut pas être négatif.", "lignes");
        }
        if (prixUnitaire.stripTrailingZeros().scale() > 2 || prixUnitaire.compareTo(MONTANT_MAX) > 0) {
            throw AuthException.formulaire(prefixe + "le prix unitaire est trop grand ou a plus de 2 décimales.", "lignes");
        }
        if (montant().compareTo(MONTANT_MAX) > 0) {
            throw AuthException.formulaire(prefixe + "le montant de la ligne est trop élevé.", "lignes");
        }
    }

    // Métier : montant de la ligne, comme l'entité le calculera (à appeler après les contrôles).
    public BigDecimal montant() {
        return quantite.multiply(prixUnitaire).setScale(2, RoundingMode.HALF_UP);
    }

    public DevisLigneRequest normalisee() {
        return new DevisLigneRequest(designation.trim(), unite.trim(), quantite, prixUnitaire);
    }
}