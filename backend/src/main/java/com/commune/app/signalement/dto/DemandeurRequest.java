package com.commune.app.signalement.dto;

import com.commune.app.commun.AuthException;

public record DemandeurRequest(
        String idPersonne,
        String nom,
        String prenom,
        String telephone) {

    public void valider() {
        if (idPersonne != null && !idPersonne.isBlank()) {
            if (idPersonne.trim().length() > 20) {
                throw AuthException.formulaire(
                        "L'identifiant de la personne ne doit pas dépasser 20 caractères.",
                        "idPersonne");
            }
            return;
        }

        exiger(nom, 100, "Le nom du demandeur", "nom");
        facultatif(prenom, 100, "Le prénom du demandeur", "prenom");
        facultatif(telephone, 30, "Le téléphone du demandeur", "telephone");
    }

    public DemandeurRequest normalisee() {
        if (idPersonne != null && !idPersonne.isBlank()) {
            return new DemandeurRequest(idPersonne.trim(), null, null, null);
        }
        return new DemandeurRequest(
                null,
                nom.trim(),
                videEnNull(prenom),
                videEnNull(telephone));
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
