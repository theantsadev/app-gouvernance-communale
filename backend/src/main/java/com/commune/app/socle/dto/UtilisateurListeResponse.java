package com.commune.app.socle.dto;

import com.commune.app.socle.entity.Utilisateur;

// Métier : informations d'un compte affichées dans la liste d'administration.
public record UtilisateurListeResponse(
        String idUtilisateur,
        String email,
        String nom,
        String prenom,
        String telephone,
        String idRole,
        String idService,
        boolean actif) {

    public static UtilisateurListeResponse fromEntity(Utilisateur utilisateur) {
        return new UtilisateurListeResponse(
                utilisateur.getIdUtilisateur(),
                utilisateur.getEmail(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getTelephone(),
                utilisateur.getRole().getIdRole(),
                utilisateur.getIdService(),
                utilisateur.isActif());
    }
}