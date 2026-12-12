package com.commune.app.socle.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Temps;

class OrdreMissionRequestTest {

    @Test
    void valideEtNormaliseLesDonnees() {
        LocalDate aujourdhui = Temps.maintenant().toLocalDate();
        OrdreMissionRequest requete = new OrdreMissionRequest(
                " INT-00001 ",
                " Centre-ville ",
                " Intervention urgente ",
                "véhicule",
                " " + aujourdhui + " ");

        requete.valider();
        OrdreMissionRequest normalisee = requete.normalisee();

        assertEquals("INT-00001", normalisee.idIntervention());
        assertEquals("Centre-ville", normalisee.destination());
        assertEquals("Intervention urgente", normalisee.motif());
        assertEquals("VEHICULE", normalisee.moyenTransport());
        assertEquals(aujourdhui, normalisee.dateEmissionAnalysee());
    }

    @Test
    void refuseUnMoyenDeTransportInconnu() {
        LocalDate aujourdhui = Temps.maintenant().toLocalDate();
        OrdreMissionRequest requete = new OrdreMissionRequest(
                "INT-00001", "Centre-ville", "Motif", "bateau", aujourdhui.toString());

        AuthException exception = assertThrows(AuthException.class, requete::valider);

        assertEquals("moyenTransport", exception.getChamp());
        assertEquals("Le moyen de transport est obligatoire : terre ou véhicule.", exception.getMessage());
    }

    @Test
    void refuseUneDateInvalideOuDansLeFutur() {
        OrdreMissionRequest dateInvalide = new OrdreMissionRequest(
                "INT-00001", "Centre-ville", "Motif", "TERRE", "12-12-2026");
        AuthException exceptionInvalide = assertThrows(AuthException.class, dateInvalide::valider);
        assertEquals("La date d'émission est invalide.", exceptionInvalide.getMessage());

        LocalDate demain = Temps.maintenant().toLocalDate().plusDays(1);
        OrdreMissionRequest dateFuture = new OrdreMissionRequest(
                "INT-00001", "Centre-ville", "Motif", "TERRE", demain.toString());
        AuthException exceptionFuture = assertThrows(AuthException.class, dateFuture::valider);
        assertEquals("dateEmission", exceptionFuture.getChamp());
    }
}
