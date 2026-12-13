package com.commune.app.socle.service;

import com.commune.app.commun.TypeObjet;

// Métier : conditions propres à l'enregistrement d'une descente pour le type d'objet traité.
public interface RegleEnregistrementDescente {

    TypeObjet typeObjet();

    void verifier(String idObjet, String idUtilisateur, String idServiceUtilisateur);
}
