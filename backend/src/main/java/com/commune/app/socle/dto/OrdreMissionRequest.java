package com.commune.app.socle.dto;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.MoyenTransport;
import com.commune.app.commun.Temps;

// Métier : données saisies pour établir un ordre de mission.
public record OrdreMissionRequest(
        String idIntervention,
        String destination,
        String motif,
        String moyenTransport,
        String dateEmission) {

    public void valider() {
        if (idIntervention == null || idIntervention.isBlank()) {
            throw AuthException.formulaire("L'intervention est obligatoire.", "idIntervention");
        }
        if (idIntervention.length() > 20) {
            throw AuthException.formulaire("L'identifiant de l'intervention ne doit pas dépasser 20 caractères.",
                    "idIntervention");
        }
        if (destination == null || destination.isBlank()) {
            throw AuthException.formulaire("La destination est obligatoire.", "destination");
        }
        if (destination.length() > 150) {
            throw AuthException.formulaire("La destination ne doit pas dépasser 150 caractères.", "destination");
        }
        if (motif == null || motif.isBlank()) {
            throw AuthException.formulaire("Le motif est obligatoire.", "motif");
        }
        if (motif.length() > 2000) {
            throw AuthException.formulaire("Le motif ne doit pas dépasser 2000 caractères.", "motif");
        }

        MoyenTransport.depuis(moyenTransport);

        if (dateEmission == null || dateEmission.isBlank()) {
            throw AuthException.formulaire("La date d'émission est obligatoire.", "dateEmission");
        }
        LocalDate date = dateEmissionAnalysee();
        if (date.isAfter(Temps.maintenant().toLocalDate())) {
            throw AuthException.formulaire("La date d'émission ne peut pas être dans le futur.", "dateEmission");
        }
    }

    public LocalDate dateEmissionAnalysee() {
        try {
            return LocalDate.parse(dateEmission.trim());
        } catch (DateTimeParseException | NullPointerException exception) {
            throw AuthException.formulaire("La date d'émission est invalide.", "dateEmission");
        }
    }

    public OrdreMissionRequest normalisee() {
        return new OrdreMissionRequest(
                idIntervention.trim(),
                destination.trim(),
                motif.trim(),
                MoyenTransport.depuis(moyenTransport).name(),
                dateEmission.trim());
    }
}
