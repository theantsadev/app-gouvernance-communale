package com.commune.app.socle.dto;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.ModeSaisie;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeVisa;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

// Métier : données saisies pour enregistrer un visa (le scan papier arrive à part).
public record VisaRequest(
        String typeVisa,
        String idObjet,
        String signataireNom,
        String signataireFonction,
        String dateVisa,
        String mode) {

    // Métier : contrôle unitaire des champs.
    public void valider() {
        TypeVisa.depuis(typeVisa);
        ModeSaisie.depuis(mode);
        exiger(idObjet, 20, "L'objet à viser", "idObjet");
        exiger(signataireNom, 150, "Le nom du signataire", "signataireNom");
        if (signataireFonction != null && signataireFonction.trim().length() > 100) {
            throw AuthException.formulaire(
                    "La fonction du signataire ne doit pas dépasser 100 caractères.",
                    "signataireFonction");
        }
        LocalDateTime date = dateVisaAnalysee();
        if (date != null && date.isAfter(Temps.maintenant().plusMinutes(1))) {
            throw AuthException.formulaire("La date du visa ne peut pas être dans le futur.", "dateVisa");
        }
    }

    // Métier : lit la date envoyée par le champ datetime-local (absente = maintenant, décidé par le service).
    public LocalDateTime dateVisaAnalysee() {
        if (dateVisa == null || dateVisa.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateVisa.trim());
        } catch (DateTimeParseException exception) {
            throw AuthException.formulaire("La date du visa est invalide.", "dateVisa");
        }
    }

    // Métier : retire les espaces et transforme la fonction vide en null (à appeler après valider).
    public VisaRequest normalisee() {
        return new VisaRequest(
                typeVisa.trim(),
                idObjet.trim(),
                signataireNom.trim(),
                signataireFonction == null || signataireFonction.isBlank() ? null : signataireFonction.trim(),
                dateVisa,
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