package com.commune.app.signalement.service;

import com.commune.app.commun.TypeVisa;
import com.commune.app.socle.service.RegleVisa;

import org.springframework.stereotype.Component;


@Component
public class RegleVisaFkt implements RegleVisa {

    @Override
    public TypeVisa typeVisa() {
        return TypeVisa.VISA_FKT;
    }

    @Override
    public void verifier(String idObjet) {
        // Métier : aucune vérification spécifique n'est encore définie pour le visa FKT générique.
    }

    @Override
    public void appliquer(String idObjet, String idUtilisateur) {
        // TODO : implémenter la logique métier pour appliquer le visa FKT.
        // Cette méthode doit vérifier que l'objet peut recevoir le visa,
        // puis appliquer les effets du visa sur l'objet.
    }
}
