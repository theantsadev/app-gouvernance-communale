package com.commune.app.socle.service;

import com.commune.app.commun.TypeVisa;


public interface RegleVisa {
    TypeVisa typeVisa();

    // Métier : vérifie les conditions d'enregistrement du visa avant sa persistance.
    void verifier(String idObjet);

    // Métier : applique les effets du visa après sa persistance.
    void appliquer(String idObjet, String idUtilisateur);
}