package com.commune.app.socle.entity;

import java.time.LocalDate;

import com.commune.app.commun.MoyenTransport;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Métier : représente un ordre de mission lié à une intervention.
@Entity
@Table(name = "ORDRE_MISSION")
public class OrdreMission {

    @Id
    @Column(name = "id_ordre_mission", length = 20)
    private String idOrdreMission;

    @Column(name = "destination", nullable = false, length = 150)
    private String destination;

    @Column(name = "motif", nullable = false, columnDefinition = "TEXT")
    private String motif;

    @Column(name = "moyen_transport", nullable = false, length = 50)
    private String moyenTransport;

    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission;

    @Column(name = "id_statut", nullable = false, length = 20)
    private String idStatut;

    @Column(name = "id_intervention", nullable = false, length = 20)
    private String idIntervention;

    @Column(name = "id_chef_service", nullable = false, length = 20)
    private String idChefService;

    @Column(name = "id_utilisateur", nullable = false, length = 20)
    private String idUtilisateur;

    protected OrdreMission() {
    }

    public OrdreMission(
            String idOrdreMission,
            String destination,
            String motif,
            MoyenTransport moyenTransport,
            LocalDate dateEmission,
            String idStatut,
            String idIntervention,
            String idChefService,
            String idUtilisateur) {
        this.idOrdreMission = idOrdreMission;
        this.destination = destination;
        this.motif = motif;
        this.moyenTransport = moyenTransport.name();
        this.dateEmission = dateEmission;
        this.idStatut = idStatut;
        this.idIntervention = idIntervention;
        this.idChefService = idChefService;
        this.idUtilisateur = idUtilisateur;
    }

    public void changerStatut(String idStatut) {
        this.idStatut = idStatut;
    }

    public String getIdOrdreMission() {
        return idOrdreMission;
    }

    public String getDestination() {
        return destination;
    }

    public String getMotif() {
        return motif;
    }

    public String getMoyenTransport() {
        return moyenTransport;
    }

    public LocalDate getDateEmission() {
        return dateEmission;
    }

    public String getIdStatut() {
        return idStatut;
    }

    public String getIdIntervention() {
        return idIntervention;
    }

    public String getIdChefService() {
        return idChefService;
    }

    public String getIdUtilisateur() {
        return idUtilisateur;
    }
}
