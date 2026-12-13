package com.commune.app.socle.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.PointGeographique;
import com.commune.app.commun.Temps;
import java.util.List;
import org.junit.jupiter.api.Test;

class DescenteRequestTest {

    @Test
    void valideEtNormaliseLesInformationsDeLaDescente() {
        DescenteRequest requete = new DescenteRequest(
                " ORM-2026-0001 ",
                " Andranonahoatra ",
                Temps.maintenant().toLocalDate().toString(),
                "08:00",
                "09:15",
                " Visite de terrain ",
                List.of(" AGT-00001 "),
                new PointGeographique(-18.9137, 47.5361));

        requete.valider();
        DescenteRequest normalisee = requete.normalisee();

        assertEquals("ORM-2026-0001", normalisee.idOrdreMission());
        assertEquals("Andranonahoatra", normalisee.localite());
        assertEquals("Visite de terrain", normalisee.observations());
        assertEquals(List.of("AGT-00001"), normalisee.idAgents());
    }

    @Test
    void refuseUneDateFutureUnOrdreManquantEtUneListeAgentsVide() {
        DescenteRequest dateFuture = requete(
                "ORM-2026-0001", Temps.maintenant().toLocalDate().plusDays(1).toString(), List.of("AGT-00001"));
        AuthException exceptionDate = assertThrows(AuthException.class, dateFuture::valider);
        assertEquals("dateDescente", exceptionDate.getChamp());

        DescenteRequest ordreManquant = requete(null, Temps.maintenant().toLocalDate().toString(), List.of("AGT-00001"));
        AuthException exceptionOrdre = assertThrows(AuthException.class, ordreManquant::valider);
        assertEquals("idOrdreMission", exceptionOrdre.getChamp());

        DescenteRequest sansAgent = requete(
                "ORM-2026-0001", Temps.maintenant().toLocalDate().toString(), List.of());
        AuthException exceptionAgent = assertThrows(AuthException.class, sansAgent::valider);
        assertEquals("idAgents", exceptionAgent.getChamp());
    }

    @Test
    void refuseLesHeuresInvalidesEtUnDepartAvantOuEgalALArrivee() {
        DescenteRequest heureInvalide = new DescenteRequest(
                "ORM-2026-0001",
                "Centre",
                Temps.maintenant().toLocalDate().toString(),
                "08:00:00",
                "09:00",
                null,
                List.of("AGT-00001"),
                null);
        AuthException exceptionHeure = assertThrows(AuthException.class, heureInvalide::valider);
        assertEquals("heureArrivee", exceptionHeure.getChamp());

        DescenteRequest departInvalide = new DescenteRequest(
                "ORM-2026-0001",
                "Centre",
                Temps.maintenant().toLocalDate().toString(),
                "10:00",
                "10:00",
                null,
                List.of("AGT-00001"),
                null);
        AuthException exceptionDepart = assertThrows(AuthException.class, departInvalide::valider);
        assertEquals("heureDepart", exceptionDepart.getChamp());
    }

    @Test
    void refuseLesDoublonsEtLesObservationsTropLongues() {
        DescenteRequest doublon = requete(
                "ORM-2026-0001",
                Temps.maintenant().toLocalDate().toString(),
                List.of("AGT-00001", " AGT-00001 "));
        AuthException exceptionDoublon = assertThrows(AuthException.class, doublon::valider);
        assertEquals("idAgents", exceptionDoublon.getChamp());

        DescenteRequest observationsLongues = new DescenteRequest(
                "ORM-2026-0001",
                "Centre",
                Temps.maintenant().toLocalDate().toString(),
                null,
                null,
                "x".repeat(2001),
                List.of("AGT-00001"),
                null);
        AuthException exceptionObservations = assertThrows(AuthException.class, observationsLongues::valider);
        assertEquals("observations", exceptionObservations.getChamp());
    }

    private static DescenteRequest requete(String idOrdreMission, String dateDescente, List<String> idAgents) {
        return new DescenteRequest(
                idOrdreMission,
                "Centre",
                dateDescente,
                null,
                null,
                null,
                idAgents,
                null);
    }
}
