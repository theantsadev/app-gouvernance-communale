package com.commune.app.socle.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "DESCENTE")
public class Descente {

    @Id
    @Column(name = "id_descente", length = 20)
    private String idDescente;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "localite", nullable = false, length = 150)
    private String localite;

    @Column(name = "date_descente", nullable = false)
    private LocalDate dateDescente;

    @Column(name = "heure_arrivee")
    private LocalTime heureArrivee;

    @Column(name = "heure_depart")
    private LocalTime heureDepart;

    @Column(name = "observations", columnDefinition = "TEXT")
    private String observations;

    @Column(name = "id_ordre_mission", length = 20)
    private String idOrdreMission;

    @Column(name = "id_utilisateur", nullable = false, length = 20)
    private String idUtilisateur;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "DESCENTE_AGENT", joinColumns = @JoinColumn(name = "id_descente"))
    @Column(name = "id_agent", nullable = false, length = 20)
    private Set<String> idAgents = new HashSet<>();

    protected Descente() {
    }

    public Descente(
            String idDescente,
            String type,
            String localite,
            LocalDate dateDescente,
            LocalTime heureArrivee,
            LocalTime heureDepart,
            String observations,
            String idOrdreMission,
            Set<String> idAgents,
            String idUtilisateur) {
        this.idDescente = idDescente;
        this.type = type;
        this.localite = localite;
        this.dateDescente = dateDescente;
        this.heureArrivee = heureArrivee;
        this.heureDepart = heureDepart;
        this.observations = observations;
        this.idOrdreMission = idOrdreMission;
        this.idAgents.addAll(idAgents);
        this.idUtilisateur = idUtilisateur;
    }

    public String getIdDescente() {
        return idDescente;
    }

    public String getType() {
        return type;
    }

    public String getLocalite() {
        return localite;
    }

    public LocalDate getDateDescente() {
        return dateDescente;
    }

    public LocalTime getHeureArrivee() {
        return heureArrivee;
    }

    public LocalTime getHeureDepart() {
        return heureDepart;
    }

    public String getObservations() {
        return observations;
    }

    public String getIdOrdreMission() {
        return idOrdreMission;
    }

    public String getIdUtilisateur() {
        return idUtilisateur;
    }

    // Métier : expose les identifiants des agents sans permettre leur modification directe.
    public Set<String> getIdAgents() {
        return Collections.unmodifiableSet(idAgents);
    }
}
