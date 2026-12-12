package com.commune.app.signalement.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.PointGeographique;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeDescente;

// Métier : données saisies pour enregistrer une descente.
public record DescenteRequest(
        String type,
        String localite,
        String dateDescente,
        String heureArrivee,
        String heureDepart,
        String observations,
        PointGeographique point,
        String idOrdreMission,
        List<String> idAgents) {

    public void valider() {
        TypeDescente typeDescente = TypeDescente.depuis(type);
        exiger(localite, "La localité", "localite");
        if (localite.trim().length() > 150) {
            throw AuthException.formulaire("La localité ne doit pas dépasser 150 caractères.", "localite");
        }

        if (dateDescente == null || dateDescente.isBlank()) {
            throw AuthException.formulaire("La date de la descente est obligatoire.", "dateDescente");
        }
        LocalDate date = dateDescenteAnalysee();
        if (date.isAfter(Temps.maintenant().toLocalDate())) {
            throw AuthException.formulaire("La date de la descente ne peut pas être dans le futur.", "dateDescente");
        }

        LocalTime arrivee = heureArriveeAnalysee();
        LocalTime depart = heureDepartAnalysee();
        if (arrivee != null && depart != null && !depart.isAfter(arrivee)) {
            throw AuthException.formulaire(
                    "L'heure de départ doit être postérieure à l'heure d'arrivée.",
                    "heureDepart");
        }

        if (point != null) {
            point.valider("point");
        }

        validerOrdreMission(typeDescente);
        validerAgents();
    }

    public LocalDate dateDescenteAnalysee() {
        try {
            return LocalDate.parse(dateDescente.trim());
        } catch (DateTimeParseException | NullPointerException exception) {
            throw AuthException.formulaire("La date de la descente est invalide.", "dateDescente");
        }
    }

    public LocalTime heureArriveeAnalysee() {
        return heureAnalysee(heureArrivee, "heureArrivee", "L'heure d'arrivée est invalide.");
    }

    public LocalTime heureDepartAnalysee() {
        return heureAnalysee(heureDepart, "heureDepart", "L'heure de départ est invalide.");
    }

    public DescenteRequest normalisee() {
        return new DescenteRequest(
                TypeDescente.depuis(type).name(),
                localite.trim(),
                dateDescente.trim(),
                videEnNull(heureArrivee),
                videEnNull(heureDepart),
                videEnNull(observations),
                point,
                videEnNull(idOrdreMission),
                idAgents == null ? List.of() : idAgents.stream().map(String::trim).toList());
    }

    private void validerOrdreMission(TypeDescente typeDescente) {
        if (typeDescente == TypeDescente.MISSION && (idOrdreMission == null || idOrdreMission.isBlank())) {
            throw AuthException.formulaire(
                    "Un ordre de mission est obligatoire pour une descente de type mission.",
                    "idOrdreMission");
        }
        if (idOrdreMission != null && idOrdreMission.trim().length() > 20) {
            throw AuthException.formulaire(
                    "L'identifiant de l'ordre de mission ne doit pas dépasser 20 caractères.",
                    "idOrdreMission");
        }
    }

    private void validerAgents() {
        if (idAgents == null) {
            return;
        }
        Set<String> identifiants = new HashSet<>();
        for (String idAgent : idAgents) {
            if (idAgent == null || idAgent.isBlank() || idAgent.trim().length() > 20) {
                throw AuthException.formulaire("Un identifiant d'agent est invalide.", "idAgents");
            }
            if (!identifiants.add(idAgent.trim())) {
                throw AuthException.formulaire("Un agent ne peut être sélectionné qu'une seule fois.", "idAgents");
            }
        }
    }

    private static LocalTime heureAnalysee(String valeur, String champ, String message) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(valeur.trim());
        } catch (DateTimeParseException exception) {
            throw AuthException.formulaire(message, champ);
        }
    }

    private static void exiger(String valeur, String libelle, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw AuthException.formulaire(libelle + " est obligatoire.", champ);
        }
    }

    private static String videEnNull(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}
