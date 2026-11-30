package com.commune.app.socle.entity;

import com.commune.app.commun.Desactivable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Métier : représente exactement la table AGENT.
@Entity
@Table(name = "AGENT")
public class Agent extends Desactivable {

    @Id
    @Column(name = "id_agent", length = 20)
    private String idAgent;

    @Column(name = "matricule", nullable = false, length = 30)
    private String matricule;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 100)
    private String prenom;

    @Column(name = "fonction", nullable = false, length = 100)
    private String fonction;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Column(name = "disponible", nullable = false)
    private boolean disponible = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fkt", referencedColumnName = "id_fkt")
    private Fkt fkt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_service", referencedColumnName = "id_service", nullable = false)
    private ServiceCommunal service;

    // Compte éventuel : géré à part, jamais modifié par la fiche agent.
    @Column(name = "id_utilisateur", length = 20)
    private String idUtilisateur;

    protected Agent() {
    }

    public Agent(
            String idAgent,
            String matricule,
            String nom,
            String prenom,
            String fonction,
            String telephone,
            ServiceCommunal service,
            Fkt fkt) {
        this.idAgent = idAgent;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.fonction = fonction;
        this.telephone = telephone;
        this.service = service;
        this.fkt = fkt;
    }

    // Métier : met à jour les informations de la fiche (le compte et l'état actif
    // ne changent pas).
    public void modifier(
            String matricule,
            String nom,
            String prenom,
            String fonction,
            String telephone,
            boolean disponible,
            ServiceCommunal service,
            Fkt fkt) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.fonction = fonction;
        this.telephone = telephone;
        this.disponible = disponible;
        this.service = service;
        this.fkt = fkt;
    }

    public String getIdAgent() {
        return idAgent;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getFonction() {
        return fonction;
    }

    public String getTelephone() {
        return telephone;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public Fkt getFkt() {
        return fkt;
    }

    public ServiceCommunal getService() {
        return service;
    }

    public String getIdUtilisateur() {
        return idUtilisateur;
    }
}