package com.commune.app.signalement.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.PointGeographique;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class SignalementRequestTest {

    @Test
    void exigeDescriptionFktServiceCanalEtDateReception() {
        SignalementRequest requete = new SignalementRequest(
                null,
                "   ",
                null,
                null,
                null,
                null,
                "",
                "",
                "",
                List.of(),
                null);

        AuthException exception = assertThrows(AuthException.class, requete::valider);

        assertEquals("description", exception.getChamp());
    }

    @Test
    void exigeLeNomPourUnNouveauDemandeur() {
        DemandeurRequest demandeur = new DemandeurRequest(null, " ", null, null);

        AuthException exception = assertThrows(AuthException.class, demandeur::valider);

        assertEquals("nom", exception.getChamp());
    }

    @Test
    void normaliseLesChampsFacultatifsEtLesDemandeursAbsents() {
        SignalementRequest requete = new SignalementRequest(
                " Objet ",
                " Description ",
                " Quartier ",
                " ",
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 2),
                " FKT-1 ",
                " EHA ",
                " LETTRE ",
                null,
                new PointGeographique(-18.9137, 47.5361));

        SignalementRequest normalisee = requete.normalisee();

        assertEquals("Objet", normalisee.objet());
        assertEquals("Description", normalisee.description());
        assertEquals("Quartier", normalisee.quartier());
        assertEquals(null, normalisee.lot());
        assertEquals("FKT-1", normalisee.idFkt());
        assertEquals(List.of(), normalisee.demandeurs());
        assertEquals(new PointGeographique(-18.9137, 47.5361), normalisee.point());
    }

    @Test
    void refuseUneLatitudeHorsLimites() {
        SignalementRequest requete = new SignalementRequest(
                null,
                "Description",
                null,
                null,
                null,
                LocalDate.of(2026, 11, 2),
                "FKT-1",
                "EHA",
                "LETTRE",
                List.of(),
                new PointGeographique(-91.0, 47.0));

        AuthException exception = assertThrows(AuthException.class, requete::valider);

        assertEquals("point", exception.getChamp());
    }
}
