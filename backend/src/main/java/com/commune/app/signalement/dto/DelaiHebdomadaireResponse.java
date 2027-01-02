package com.commune.app.signalement.dto;

import java.math.BigDecimal;

public record DelaiHebdomadaireResponse(
        String periode,
        BigDecimal moyenneJoursOuvres) {
}
