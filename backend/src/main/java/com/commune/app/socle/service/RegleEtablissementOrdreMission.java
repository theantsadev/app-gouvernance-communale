package com.commune.app.socle.service;

import com.commune.app.commun.TypeObjet;

// Métier : conditions propres à l'établissement d'un ordre de mission pour le type d'objet traité.
public interface RegleEtablissementOrdreMission {

    TypeObjet typeObjet();

    void verifier(String idObjet, String idUtilisateur, String idServiceUtilisateur);
}
