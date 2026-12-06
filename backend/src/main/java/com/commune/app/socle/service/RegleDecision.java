package com.commune.app.socle.service;

import com.commune.app.commun.ResultatDecision;
import com.commune.app.commun.TypeDecision;

// Métier : conditions et effets propres à un type de décision (statuts, historique).
// Appelée dans la transaction de l'enregistrement : toute exception annule la décision.
public interface RegleDecision {

    TypeDecision typeDecision();

    // Métier : vérifie que l'objet peut recevoir la décision, puis applique ses effets.
    void appliquer(String idObjet, ResultatDecision resultat, String motif, String idUtilisateur);
}
