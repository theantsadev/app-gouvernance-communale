package com.commune.app.signalement.dto;

import com.commune.app.socle.entity.Personne;

public record PersonneResponse(
        String idPersonne,
        String nom,
        String prenom,
        String telephone) {

    public static PersonneResponse fromEntity(Personne personne) {
        return new PersonneResponse(
                personne.getIdPersonne(),
                personne.getNom(),
                personne.getPrenom(),
                personne.getTelephone());
    }
}
