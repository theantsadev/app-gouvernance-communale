package com.commune.app.signalement.dto;

import java.time.LocalDateTime;

public record SignalementSuiviResponse(
        String idAction,
        LocalDateTime dateAction,
        String action,
        String libelleAction,
        String idStatutAvant,
        String libelleStatutAvant,
        String idStatutApres,
        String libelleStatutApres,
        String nomAuteur,
        String motif) {
}
