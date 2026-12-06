package com.commune.app.socle.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Temps;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class DecisionRequestTest {

    @Test
    void normaliseLesChampsEtTransformeUnMotifVideEnNull() {
        String dateSaisie = Temps.maintenant().minusHours(1).withSecond(0).withNano(0).toString();
        DecisionRequest requete = new DecisionRequest(
                "DECISION_DEVIS_MAIRE",
                " DEV-00001 ",
                "FAVORABLE",
                "   ",
                " Maire ",
                " " + dateSaisie + " ",
                "ELECTRONIQUE");

        requete.valider();
        DecisionRequest normalisee = requete.normalisee();

        assertEquals("DEV-00001", normalisee.idObjet());
        assertNull(normalisee.motif());
        assertEquals("Maire", normalisee.decideurNom());
        assertEquals(dateSaisie, normalisee.dateDecision());
    }

    @Test
    void exigeUnMotifPourUneDecisionDefavorable() {
        DecisionRequest requete = new DecisionRequest(
                "DECISION_DEVIS_MAIRE",
                "DEV-00001",
                "DEFAVORABLE",
                " ",
                "Maire",
                null,
                "ELECTRONIQUE");

        AuthException exception = assertThrows(AuthException.class, requete::valider);

        assertEquals("motif", exception.getChamp());
        assertEquals("Le motif est obligatoire pour une décision défavorable.", exception.getMessage());
    }

    @Test
    void refuseUneDateDeDecisionTropDansLeFutur() {
        String dateFuture = Temps.maintenant().plusMinutes(2).withNano(0).toString();
        DecisionRequest requete = new DecisionRequest(
                "DECISION_DEVIS_MAIRE",
                "DEV-00001",
                "FAVORABLE",
                null,
                "Maire",
                dateFuture,
                "ELECTRONIQUE");

        AuthException exception = assertThrows(AuthException.class, requete::valider);

        assertEquals("dateDecision", exception.getChamp());
    }
}
