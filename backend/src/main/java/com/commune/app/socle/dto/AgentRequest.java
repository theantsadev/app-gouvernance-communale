package com.commune.app.socle.dto;

import com.commune.app.commun.AuthException;

// Métier : données saisies pour créer ou modifier une fiche agent.
public record AgentRequest(
        String matricule,
        String nom,
        String prenom,
        String fonction,
        String telephone,
        boolean disponible,
        String idService,
        String idFkt) {

    // Métier : contrôle unitaire des champs.
    public void valider() {
        exiger(matricule, 30, "Le matricule", "matricule");
        exiger(nom, 100, "Le nom", "nom");
        exiger(prenom, 100, "Le prénom", "prenom");
        exiger(fonction, 100, "La fonction", "fonction");
        exiger(idService, 20, "Le service", "idService");
        if (telephone != null && telephone.trim().length() > 30) {
            throw AuthException.formulaire(
                    "Le téléphone ne doit pas dépasser 30 caractères.",
                    "telephone");
        }
    }

    // Métier : retire les espaces et transforme les champs facultatifs vides en null.
    public AgentRequest normalisee() {
        return new AgentRequest(
                matricule.trim(),
                nom.trim(),
                prenom.trim(),
                fonction.trim(),
                videEnNull(telephone),
                disponible,
                idService.trim(),
                videEnNull(idFkt));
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

    private static String videEnNull(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}