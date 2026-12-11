package com.commune.app.socle.service;

import com.commune.app.commun.TypeObjet;

// Métier : conditions et effets de la clôture d'une intervention, propres au type d'objet traité.
// Appelée dans la transaction de la clôture : toute exception annule la clôture.
public interface RegleClotureIntervention {

    TypeObjet typeObjet();

    // Métier : vérifie le périmètre de l'utilisateur et l'état de l'objet, puis
    // applique la clôture à l'objet.
    void cloturer(String idObjet, String idUtilisateur, String idServiceUtilisateur);
}
