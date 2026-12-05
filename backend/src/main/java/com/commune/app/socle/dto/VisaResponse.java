package com.commune.app.socle.dto;

import com.commune.app.socle.entity.Visa;

import java.time.LocalDateTime;

// Métier : visa retourné par l'API.
public record VisaResponse(
        String idVisa,
        String typeVisa,
        String typeObjet,
        String idObjet,
        String signataireNom,
        String signataireFonction,
        LocalDateTime dateVisa,
        String mode,
        String idEnregistrePar) {

    public static VisaResponse fromEntity(Visa visa) {
        return new VisaResponse(
                visa.getIdVisa(),
                visa.getTypeVisa(),
                visa.getTypeObjet(),
                visa.getIdObjet(),
                visa.getSignataireNom(),
                visa.getSignataireFonction(),
                visa.getDateVisa(),
                visa.getMode(),
                visa.getIdEnregistrePar());
    }
}