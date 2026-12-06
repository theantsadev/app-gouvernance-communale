package com.commune.app.socle.dto;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.ModeSaisie;
import com.commune.app.commun.ResultatDecision;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeDecision;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

// Métier : données saisies pour enregistrer une décision (le scan papier arrive à part).
public record DecisionRequest(
        String typeDecision,
        String idObjet,
        String resultat,
        String motif,
        String decideurNom,
        String dateDecision,
        String mode) {

    // Métier : contrôle unitaire des champs.
    public void valider() {
        TypeDecision.depuis(typeDecision);
        ResultatDecision resultatValide = ResultatDecision.depuis(resultat);
        ModeSaisie.depuis(mode);
        exiger(idObjet, 20, "L'identifiant de l'objet", "idObjet");
        exiger(decideurNom, 100, "Le nom du décideur", "decideurNom");
        if (motif != null && motif.trim().length() > 2000) {
            throw AuthException.formulaire("Le motif ne doit pas dépasser 2000 caractères.", "motif");
        }
        if (resultatValide == ResultatDecision.DEFAVORABLE && (motif == null || motif.isBlank())) {
            throw AuthException.formulaire("Le motif est obligatoire pour une décision défavorable.", "motif");
        }
        LocalDateTime date = dateDecisionAnalysee();
        if (date != null && date.isAfter(Temps.maintenant().plusMinutes(1))) {
            throw AuthException.formulaire("La date de la décision ne peut pas être dans le futur.", "dateDecision");
        }
    }

    // Métier : lit la date du champ datetime-local (absente = maintenant, décidée par le service).
    public LocalDateTime dateDecisionAnalysee() {
        if (dateDecision == null || dateDecision.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateDecision.trim());
        } catch (DateTimeParseException exception) {
            throw AuthException.formulaire("La date de la décision est invalide.", "dateDecision");
        }
    }

    // Métier : retire les espaces et transforme un motif vide en null (à appeler après valider).
    public DecisionRequest normalisee() {
        return new DecisionRequest(
                typeDecision.trim(),
                idObjet.trim(),
                resultat.trim(),
                motif == null || motif.isBlank() ? null : motif.trim(),
                decideurNom.trim(),
                dateDecision == null ? null : dateDecision.trim(),
                mode.trim());
    }

    private static void exiger(String valeur, int longueurMax, String libelle, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw AuthException.formulaire(libelle + " est obligatoire.", champ);
        }
        if (valeur.trim().length() > longueurMax) {
            throw AuthException.formulaire(
                    libelle + " ne doit pas dépasser " + longueurMax + " caractères.",
                    champ);
        }
    }
}
