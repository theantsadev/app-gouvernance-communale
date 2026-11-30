package com.commune.app.socle.dto;

public record InfoPersonnelle(String nom, String prenom, String telephone) {
    public InfoPersonnelle {
        nom = (nom == null) ? null : nom.trim();
        prenom = (prenom == null) ? null : prenom.trim();
        telephone = (telephone == null) ? null : telephone.trim();
    }

    public void valider() {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }
    }

}
