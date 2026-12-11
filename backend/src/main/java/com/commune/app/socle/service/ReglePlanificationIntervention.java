package com.commune.app.socle.service;

import com.commune.app.commun.TypeObjet;

// Métier : conditions et effets propres à la planification d'une intervention.
public interface ReglePlanificationIntervention {

    TypeObjet typeObjet();

    void planifier(String idObjet, String idUtilisateur, String idServiceUtilisateur);
}
