package com.commune.app.signalement.dto;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Temps;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

// Métier : données saisies pour établir un devis.
public record DevisRequest(
        String idSignalement,
        String dateEtablissement,
        List<DevisLigneRequest> lignes) {

    private static final int LIGNES_MAX = 100;
    private static final BigDecimal MONTANT_TOTAL_MAX = new BigDecimal("999999999999.99");

    // Métier : contrôle unitaire des champs.
    public void valider() {
        if (idSignalement == null || idSignalement.isBlank()) {
            throw AuthException.formulaire("Le signalement est obligatoire.", "idSignalement");
        }
        LocalDateTime date = dateEtablissementAnalysee();
        if (date == null) {
            throw AuthException.formulaire("La date d'établissement est obligatoire.", "dateEtablissement");
        }
        if (date.isAfter(Temps.maintenant().plusMinutes(1))) {
            throw AuthException.formulaire("La date d'établissement ne peut pas être dans le futur.", "dateEtablissement");
        }
        if (lignes == null || lignes.isEmpty()) {
            throw AuthException.formulaire("Le devis doit contenir au moins une ligne.", "lignes");
        }
        if (lignes.size() > LIGNES_MAX) {
            throw AuthException.formulaire("Un devis ne peut pas dépasser " + LIGNES_MAX + " lignes.", "lignes");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (int index = 0; index < lignes.size(); index++) {
            DevisLigneRequest ligne = lignes.get(index);
            if (ligne == null) {
                throw AuthException.formulaire("Ligne " + (index + 1) + " : elle est vide.", "lignes");
            }
            ligne.valider(index + 1);
            total = total.add(ligne.montant());
        }
        if (total.compareTo(MONTANT_TOTAL_MAX) > 0) {
            throw AuthException.formulaire("Le montant total du devis est trop élevé.", "lignes");
        }
    }

    // Métier : lit la date envoyée par le champ datetime-local ("2026-12-06T10:30").
    public LocalDateTime dateEtablissementAnalysee() {
        if (dateEtablissement == null || dateEtablissement.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateEtablissement.trim());
        } catch (DateTimeParseException exception) {
            throw AuthException.formulaire("La date d'établissement est invalide.", "dateEtablissement");
        }
    }

    // Métier : retire les espaces (à appeler après valider).
    public DevisRequest normalisee() {
        return new DevisRequest(
                idSignalement.trim(),
                dateEtablissement,
                lignes.stream().map(DevisLigneRequest::normalisee).toList());
    }
}