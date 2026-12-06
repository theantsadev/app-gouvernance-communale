package com.commune.app.socle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

// Métier : représente une décision prise sur un objet.
@Entity
@Table(name = "DECISION")
public class Decision {

    @Id
    @Column(name = "id_decision", length = 20)
    private String idDecision;

    @Column(name = "type_objet", nullable = false, length = 30)
    private String typeObjet;

    @Column(name = "id_objet", nullable = false, length = 20)
    private String idObjet;

    @Column(name = "type_decision", nullable = false, length = 50)
    private String typeDecision;

    @Column(name = "resultat", nullable = false, length = 50)
    private String resultat;

    @Column(name = "motif", columnDefinition = "TEXT")
    private String motif;

    @Column(name = "decideur_nom", nullable = false, length = 100)
    private String decideurNom;

    @Column(name = "date_decision", nullable = false)
    private LocalDateTime dateDecision;

    @Column(name = "mode", nullable = false, length = 20)
    private String mode;

    @Column(name = "id_enregistre_par", nullable = false, length = 20)
    private String idEnregistrePar;

    protected Decision() {
    }

    public Decision(
            String idDecision,
            String typeObjet,
            String idObjet,
            String typeDecision,
            String resultat,
            String motif,
            String decideurNom,
            LocalDateTime dateDecision,
            String mode,
            String idEnregistrePar) {
        this.idDecision = idDecision;
        this.typeObjet = typeObjet;
        this.idObjet = idObjet;
        this.typeDecision = typeDecision;
        this.resultat = resultat;
        this.motif = motif;
        this.decideurNom = decideurNom;
        this.dateDecision = dateDecision;
        this.mode = mode;
        this.idEnregistrePar = idEnregistrePar;
    }

    public String getIdDecision() {
        return idDecision;
    }

    public String getTypeObjet() {
        return typeObjet;
    }

    public String getIdObjet() {
        return idObjet;
    }

    public String getTypeDecision() {
        return typeDecision;
    }

    public String getResultat() {
        return resultat;
    }

    public String getMotif() {
        return motif;
    }

    public String getDecideurNom() {
        return decideurNom;
    }

    public LocalDateTime getDateDecision() {
        return dateDecision;
    }

    public String getMode() {
        return mode;
    }

    public String getIdEnregistrePar() {
        return idEnregistrePar;
    }
}
