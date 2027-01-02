package com.commune.app.signalement.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record StatistiquesSignalementResponse(
        LocalDate dateReceptionDebut,
        LocalDate dateReceptionFin,
        long nombreSignalements,
        long nombreClotures,
        long nombreEnCours,
        long nombreEnAttente,
        long nombreAnnules,
        BigDecimal delaiMoyenJoursOuvres,
        List<StatistiqueCategorieResponse> signalementsParFkt,
        List<StatistiqueCategorieResponse> signalementsParType,
        List<DelaiHebdomadaireResponse> delaisParSemaine,
        List<StatistiqueCategorieResponse> interventionsParEtat) {
}
