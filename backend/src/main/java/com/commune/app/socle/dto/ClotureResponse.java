package com.commune.app.socle.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ClotureResponse(
        String idIntervention,
        String idStatut,
        String libelleStatut,
        String rapport,
        BigDecimal coutReel,
        LocalDate dateCloture) {
}
