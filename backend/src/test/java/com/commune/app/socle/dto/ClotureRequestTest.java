package com.commune.app.socle.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Temps;

class ClotureRequestTest {

    @Test
    void valideEtNormaliseLesDonneesDeCloture() {
        LocalDate aujourdhui = Temps.maintenant().toLocalDate();
        ClotureRequest requete = new ClotureRequest(
                " Rapport de travaux ",
                new BigDecimal("999999999999.99"),
                aujourdhui.toString());

        requete.valider();
        ClotureRequest normalisee = requete.normalisee();

        assertEquals("Rapport de travaux", normalisee.rapport());
        assertEquals(aujourdhui, normalisee.dateClotureAnalysee());
    }

    @Test
    void refuseUnCoutNegatifOuTropPrecis() {
        LocalDate aujourdhui = Temps.maintenant().toLocalDate();
        ClotureRequest requete = new ClotureRequest(
                "Rapport",
                new BigDecimal("1.001"),
                aujourdhui.toString());

        AuthException exception = assertThrows(AuthException.class, requete::valider);

        assertEquals("coutReel", exception.getChamp());
    }

    @Test
    void refuseUneDateInvalideEtUneDateFuture() {
        ClotureRequest dateInvalide = new ClotureRequest("Rapport", BigDecimal.ZERO, "11-12-2026");
        AuthException exceptionInvalide = assertThrows(AuthException.class, dateInvalide::valider);
        assertEquals("La date de clôture est invalide.", exceptionInvalide.getMessage());

        LocalDate demain = Temps.maintenant().toLocalDate().plusDays(1);
        ClotureRequest dateFuture = new ClotureRequest("Rapport", BigDecimal.ZERO,
                demain.toString());
        AuthException exceptionFuture = assertThrows(AuthException.class, dateFuture::valider);
        assertEquals("dateCloture", exceptionFuture.getChamp());
    }
}
