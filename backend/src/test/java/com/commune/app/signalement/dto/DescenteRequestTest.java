package com.commune.app.signalement.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.PointGeographique;
import com.commune.app.commun.Temps;

class DescenteRequestTest {

    @Test
    void valideEtNormaliseUneDescenteMission() {
        LocalDate aujourdHui = Temps.maintenant().toLocalDate();
        DescenteRequest requete = new DescenteRequest(
                " mission ",
                " Andranonahoatra ",
                aujourdHui.toString(),
                "08:00",
                "09:15",
                " Visite de terrain ",
                new PointGeographique(-18.9137, 47.5361),
                " ORM-2026-0001 ",
                List.of(" AGT-00001 "));

        requete.valider();
        DescenteRequest normalisee = requete.normalisee();

        assertEquals("MISSION", normalisee.type());
        assertEquals("Andranonahoatra", normalisee.localite());
        assertEquals("ORM-2026-0001", normalisee.idOrdreMission());
        assertEquals("Visite de terrain", normalisee.observations());
        assertEquals(List.of("AGT-00001"), normalisee.idAgents());
    }

    @Test
    void autoriseUneDescenteControleSansOrdreDeMission() {
        LocalDate aujourdHui = Temps.maintenant().toLocalDate();
        DescenteRequest requete = new DescenteRequest(
                "CONTROLE", "Andranonahoatra", aujourdHui.toString(),
                null, null, null, null, null, List.of());

        requete.valider();

        assertNull(requete.normalisee().idOrdreMission());
    }

    @Test
    void refuseUneDateFutureEtUnOrdreManquantPourUneMission() {
        DescenteRequest dateFuture = new DescenteRequest(
                "MISSION", "Andranonahoatra",
                Temps.maintenant().toLocalDate().plusDays(1).toString(),
                null, null, null, null, "ORM-2026-0001", List.of());
        AuthException exceptionDate = assertThrows(AuthException.class, dateFuture::valider);
        assertEquals("dateDescente", exceptionDate.getChamp());

        DescenteRequest ordreManquant = new DescenteRequest(
                "MISSION", "Andranonahoatra",
                Temps.maintenant().toLocalDate().toString(),
                null, null, null, null, null, List.of());
        AuthException exceptionOrdre = assertThrows(AuthException.class, ordreManquant::valider);
        assertEquals("idOrdreMission", exceptionOrdre.getChamp());
    }

    @Test
    void refuseUneHeureDeDepartAvantOuEgaleALArrivee() {
        DescenteRequest requete = new DescenteRequest(
                "CONTROLE",
                "Andranonahoatra",
                Temps.maintenant().toLocalDate().toString(),
                "10:00",
                "10:00",
                null,
                null,
                null,
                List.of());

        AuthException exception = assertThrows(AuthException.class, requete::valider);

        assertEquals("heureDepart", exception.getChamp());
    }
}
