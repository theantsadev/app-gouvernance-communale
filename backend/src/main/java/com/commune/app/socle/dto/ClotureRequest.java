package com.commune.app.socle.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Temps;

public record ClotureRequest(String rapport, BigDecimal coutReel, String dateCloture) {

    private static final BigDecimal COUT_REEL_MAX = new BigDecimal("999999999999.99");

    public void valider() {
        if (rapport == null || rapport.isBlank()) {
            throw AuthException.formulaire("Le rapport est obligatoire.", "rapport");
        }
        if (rapport.length() > 5000) {
            throw AuthException.formulaire("Le rapport ne doit pas dépasser 5000 caractères.", "rapport");
        }
        if (coutReel == null) {
            throw AuthException.formulaire("Le coût réel est obligatoire.", "coutReel");
        }
        if (coutReel.signum() < 0
                || coutReel.stripTrailingZeros().scale() > 2
                || coutReel.compareTo(COUT_REEL_MAX) > 0) {
            throw AuthException.formulaire(
                    "Le coût réel doit être positif ou nul, comporter au plus 2 décimales et ne pas dépasser 999999999999.99.",
                    "coutReel");
        }
        if (dateCloture == null || dateCloture.isBlank()) {
            throw AuthException.formulaire("La date de clôture est obligatoire.", "dateCloture");
        }

        LocalDate date = dateClotureAnalysee();
        if (date.isAfter(Temps.maintenant().toLocalDate())) {
            throw AuthException.formulaire("La date de clôture ne peut pas être dans le futur.", "dateCloture");
        }
    }

    public ClotureRequest normalisee() {
        return new ClotureRequest(rapport.trim(), coutReel, dateCloture);
    }

    public LocalDate dateClotureAnalysee() {
        try {
            return LocalDate.parse(dateCloture);
        } catch (DateTimeParseException exception) {
            throw AuthException.formulaire("La date de clôture est invalide.", "dateCloture");
        }
    }
}
