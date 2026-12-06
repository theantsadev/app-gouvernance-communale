package com.commune.app.signalement.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Métier : représente la table DEVIS avec ses lignes (un signalement peut avoir plusieurs versions).
@Entity
@Table(name = "DEVIS")
public class Devis {

    @Id
    @Column(name = "id_devis", length = 20)
    private String idDevis;

    @Column(name = "version", nullable = false)
    private int version;

    @Column(name = "montant_total", precision = 14, scale = 2)
    private BigDecimal montantTotal;

    @Column(name = "date_etablissement", nullable = false)
    private LocalDateTime dateEtablissement;

    @Column(name = "id_statut", nullable = false, length = 20)
    private String idStatut;

    @Column(name = "id_signalement", nullable = false, length = 20)
    private String idSignalement;

    @Column(name = "id_utilisateur", nullable = false, length = 20)
    private String idUtilisateur;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_devis", nullable = false)
    @OrderBy("idDevisLigne ASC")
    private List<DevisLigne> lignes = new ArrayList<>();

    protected Devis() {
    }

    public Devis(
            String idDevis,
            int version,
            LocalDateTime dateEtablissement,
            String idStatut,
            String idSignalement,
            String idUtilisateur,
            List<DevisLigne> lignes) {
        this.idDevis = idDevis;
        this.version = version;
        this.dateEtablissement = dateEtablissement;
        this.idStatut = idStatut;
        this.idSignalement = idSignalement;
        this.idUtilisateur = idUtilisateur;
        this.lignes.addAll(lignes);
        // Métier : le total est la somme des montants de lignes
        this.montantTotal = lignes.stream()
                .map(DevisLigne::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getIdDevis() {
        return idDevis;
    }

    public int getVersion() {
        return version;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public LocalDateTime getDateEtablissement() {
        return dateEtablissement;
    }

    public String getIdStatut() {
        return idStatut;
    }

    // Métier : change le statut du devis (validation ou refus par le maire).
    public void changerStatut(String idStatut) {
        this.idStatut = idStatut;
    }

    public String getIdSignalement() {
        return idSignalement;
    }

    public String getIdUtilisateur() {
        return idUtilisateur;
    }

    // Métier : lecture seule, les lignes d'un devis ne changent plus (un refus donne une nouvelle version).
    public List<DevisLigne> getLignes() {
        return Collections.unmodifiableList(lignes);
    }
}