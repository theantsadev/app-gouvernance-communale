package com.commune.app.socle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

// Métier : représente exactement la table UTILISATEUR avec les noms camelCase.
@Entity
@Table(name = "UTILISATEUR")
public class Utilisateur {

    @Id
    @Column(name = "id_utilisateur", length = 20)
    private String idUtilisateur;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "mot_de_passe_hash", nullable = false, length = 255)
    private String motDePasseHash;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 100)
    private String prenom;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(name = "date_modification")
    private LocalDateTime dateModification = LocalDateTime.now();

    @Column(name = "actif")
    private boolean actif = true;

    @Column(name = "id_service", length = 20)
    private String idService;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_role", referencedColumnName = "id_role", nullable = false)
    private Role role;

    public Set<String> getPermissions() {
        return this.getRole()
                .getPermissions()
                .stream()
                .filter(p -> p.getIdService() == null
                        || this.getIdService() == null
                        || p.getIdService().equals(this.getIdService()))
                .map(permission -> permission.getIdPermission())
                .collect(Collectors.toSet());

    }

    protected Utilisateur() {
    }

    public Utilisateur(
            String idUtilisateur,
            String email,
            String motDePasseHash,
            String nom,
            String prenom,
            String telephone,
            Role role,
            String idService) {
        this.idUtilisateur = idUtilisateur;
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.role = role;
        this.idService = idService;
    }

    public String getIdUtilisateur() {
        return idUtilisateur;
    }

    public String getEmail() {
        return email;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public boolean isActif() {
        return actif;
    }

    public String getIdService() {
        return idService;
    }

    public Role getRole() {
        return role;
    }

    // Métier : désactive le compte (jamais de suppression).
    public void desactiver() {
        this.actif = false;
        this.dateModification = LocalDateTime.now();
    }

    // Métier : remplace le hash du mot de passe.
    public void changerMotDePasseHash(String nouveauHash) {
        this.motDePasseHash = nouveauHash;
        this.dateModification = LocalDateTime.now();
    }
}
