package com.commune.app.signalement.dto;

import com.commune.app.signalement.entity.Devis;
import com.commune.app.socle.entity.Statut;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Métier : devis retourné par l'API (liste et consultation).
public record DevisResponse(
        String idDevis,
        String idSignalement,
        int version,
        BigDecimal montantTotal,
        LocalDateTime dateEtablissement,
        String idStatut,
        String libelleStatut,
        boolean modifiable,
        String idUtilisateur,
        List<DevisLigneResponse> lignes) {

    public static DevisResponse fromEntity(Devis devis, Statut statut) {
        return new DevisResponse(
                devis.getIdDevis(),
                devis.getIdSignalement(),
                devis.getVersion(),
                devis.getMontantTotal(),
                devis.getDateEtablissement(),
                devis.getIdStatut(),
                statut.getLibelle(),
                statut.isModifiable(),
                devis.getIdUtilisateur(),
                devis.getLignes().stream().map(DevisLigneResponse::fromEntity).toList());
    }
}