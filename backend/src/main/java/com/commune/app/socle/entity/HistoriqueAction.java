package com.commune.app.socle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "HISTORIQUE_ACTION")
public class HistoriqueAction {

    @Id
    @Column(name = "id_action", length = 20)
    private String idAction;

    @Column(name = "date_action", nullable = false)
    private LocalDateTime dateAction;

    @Column(name = "type_objet", nullable = false, length = 30)
    private String typeObjet;

    @Column(name = "id_objet", nullable = false, length = 20)
    private String idObjet;

    @Column(name = "action", nullable = false, length = 40)
    private String action;

    @Column(name = "motif")
    private String motif;

    @Column(name = "details")
    private String details;

    @Column(name = "id_utilisateur", nullable = false, length = 20)
    private String idUtilisateur;

    @Column(name = "id_statut_apres", length = 20)
    private String idStatutApres;

    @Column(name = "id_statut_avant", length = 20)
    private String idStatutAvant;

    protected HistoriqueAction() {
    }

    public HistoriqueAction(
            String idAction,
            LocalDateTime dateAction,
            String typeObjet,
            String idObjet,
            String action,
            String details,
            String idUtilisateur,
            String idStatutApres,
            String idStatutAvant) {
        this.idAction = idAction;
        this.dateAction = dateAction;
        this.typeObjet = typeObjet;
        this.idObjet = idObjet;
        this.action = action;
        this.details = details;
        this.idUtilisateur = idUtilisateur;
        this.idStatutApres = idStatutApres;
        this.idStatutAvant = idStatutAvant;
    }

    public String getIdAction() {
        return idAction;
    }

    public LocalDateTime getDateAction() {
        return dateAction;
    }

    public String getTypeObjet() {
        return typeObjet;
    }

    public String getIdObjet() {
        return idObjet;
    }

    public String getAction() {
        return action;
    }

    public String getMotif() {
        return motif;
    }

    public String getDetails() {
        return details;
    }

    public String getIdUtilisateur() {
        return idUtilisateur;
    }

    public String getIdStatutApres() {
        return idStatutApres;
    }

    public String getIdStatutAvant() {
        return idStatutAvant;
    }
}
