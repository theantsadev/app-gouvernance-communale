package com.commune.app.socle.service;

import com.commune.app.commun.TypeObjet;

/**
 * RegleIntervention
 */
public interface RegleIntervention {
    TypeObjet typeObjet();

    // Métier : vérifie que l'objet peut recevoir l'intervention, puis applique ses
    // effets.
    void appliquer(String idObjet);
}
