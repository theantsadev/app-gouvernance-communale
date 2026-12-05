package com.commune.app.signalement.dto;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.PointGeographique;
import java.time.LocalDate;
import java.util.List;

public record SignalementRequest(
        String objet,
        String description,
        String quartier,
        String lot,
        LocalDate dateLettre,
        LocalDate dateReception,
        String idFkt,
        String idService,
        String idCanal,
        List<DemandeurRequest> demandeurs,
        PointGeographique point) {

    public void valider() {
        exiger(description, "La description", "description");
        exiger(idFkt, "Le FKT", "idFkt");
        exiger(idService, "Le service", "idService");
        exiger(idCanal, "Le canal de réception", "idCanal");
        if (dateReception == null) {
            throw AuthException.formulaire("La date de réception est obligatoire.", "dateReception");
        }
        if (point != null) {
            point.valider("point");
        }
        facultatif(quartier, 50, "Le quartier", "quartier");

        if (demandeurs != null) {
            for (DemandeurRequest demandeur : demandeurs) {
                if (demandeur == null) {
                    throw AuthException.formulaire("Un demandeur est invalide.", "demandeurs");
                }
                demandeur.valider();
            }
        }
    }

    public SignalementRequest normalisee() {
        return new SignalementRequest(
                videEnNull(objet),
                description.trim(),
                videEnNull(quartier),
                videEnNull(lot),
                dateLettre,
                dateReception,
                idFkt.trim(),
                idService.trim(),
                idCanal.trim(),
                demandeurs == null
                        ? List.of()
                        : demandeurs.stream().map(DemandeurRequest::normalisee).toList(),
                point);
    }

    private static void exiger(String valeur, String libelle, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw AuthException.formulaire(libelle + " est obligatoire.", champ);
        }
    }

    private static void facultatif(String valeur, int longueurMax, String libelle, String champ) {
        if (valeur != null && valeur.trim().length() > longueurMax) {
            throw AuthException.formulaire(
                    libelle + " ne doit pas dépasser " + longueurMax + " caractères.",
                    champ);
        }
    }

    private static String videEnNull(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}
