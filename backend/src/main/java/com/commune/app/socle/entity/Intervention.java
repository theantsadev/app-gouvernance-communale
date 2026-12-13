package com.commune.app.socle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

// Métier : représente une intervention planifiée sur un signalement ou une plainte.
@Entity
@Table(name = "INTERVENTION")
public class Intervention {

    @Id
    @Column(name = "id_intervention", length = 20)
    private String idIntervention;

    @Column(name = "type_objet", nullable = false, length = 30)
    private String typeObjet;

    @Column(name = "id_objet", nullable = false, length = 20)
    private String idObjet;

    @Column(name = "date_prevue", nullable = false)
    private LocalDate datePrevue;

    @Column(name = "rapport", columnDefinition = "TEXT")
    private String rapport;

    @Column(name = "cout_reel", precision = 14, scale = 2)
    private BigDecimal coutReel;

    @Column(name = "date_cloture")
    private LocalDate dateCloture;

    @Column(name = "id_statut", nullable = false, length = 20)
    private String idStatut;

    @Column(name = "id_utilisateur", nullable = false, length = 20)
    private String idUtilisateur;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "INTERVENTION_AGENT",
            joinColumns = @JoinColumn(name = "id_intervention"),
            inverseJoinColumns = @JoinColumn(name = "id_agent"))
    private Set<Agent> agents = new HashSet<>();

    protected Intervention() {
    }

    public Intervention(
            String idIntervention,
            String typeObjet,
            String idObjet,
            LocalDate datePrevue,
            String idStatut,
            String idUtilisateur,
            Set<Agent> agents) {
        this.idIntervention = idIntervention;
        this.typeObjet = typeObjet;
        this.idObjet = idObjet;
        this.datePrevue = datePrevue;
        this.idStatut = idStatut;
        this.idUtilisateur = idUtilisateur;
        this.agents.addAll(agents);
    }

    public String getIdIntervention() {
        return idIntervention;
    }

    public String getTypeObjet() {
        return typeObjet;
    }

    public String getIdObjet() {
        return idObjet;
    }

    public LocalDate getDatePrevue() {
        return datePrevue;
    }

    public String getRapport() {
        return rapport;
    }

    public BigDecimal getCoutReel() {
        return coutReel;
    }

    public LocalDate getDateCloture() {
        return dateCloture;
    }

    public String getIdStatut() {
        return idStatut;
    }

    // Métier : change le statut de l'intervention après une action de workflow.
    public void changerStatut(String idStatut) {
        this.idStatut = idStatut;
    }

    // Métier : enregistre la clôture (rapport, coût réel, date) et le nouveau statut.
    public void cloturer(String rapport, BigDecimal coutReel, LocalDate dateCloture, String idStatutCloture) {
        this.rapport = rapport;
        this.coutReel = coutReel;
        this.dateCloture = dateCloture;
        this.idStatut = idStatutCloture;
    }

    public String getIdUtilisateur() {
        return idUtilisateur;
    }

    public Set<Agent> getAgents() {
        return Collections.unmodifiableSet(agents);
    }
}
