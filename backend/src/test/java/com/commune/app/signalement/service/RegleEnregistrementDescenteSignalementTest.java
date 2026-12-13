package com.commune.app.signalement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegleEnregistrementDescenteSignalementTest {

    @Mock
    private SignalementRepository signalementRepository;

    private RegleEnregistrementDescenteSignalement regle;

    @BeforeEach
    void preparer() {
        regle = new RegleEnregistrementDescenteSignalement(signalementRepository);
    }

    @Test
    void indiqueLeTypeSignalementEtAccepteLeStatutOrdreVise() {
        when(signalementRepository.findPourModification("SIG-2026-0001"))
                .thenReturn(Optional.of(signalement(Statuts.Signalement.ORDRE_MISSION_VISE.idStatut())));

        assertEquals(TypeObjet.SIGNALEMENT, regle.typeObjet());
        regle.verifier("SIG-2026-0001", "UTI-00001", "SRV-01");

        verify(signalementRepository).findPourModification("SIG-2026-0001");
    }

    @Test
    void refuseUnServiceHorsPerimetre() {
        when(signalementRepository.findPourModification("SIG-2026-0001"))
                .thenReturn(Optional.of(signalement(Statuts.Signalement.ORDRE_MISSION_VISE.idStatut())));

        AuthException exception = assertThrows(
                AuthException.class,
                () -> regle.verifier("SIG-2026-0001", "UTI-00001", "SRV-02"));

        assertEquals("PERMISSION_REFUSEE", exception.getCode());
    }

    @Test
    void refuseUnSignalementDontLeStatutNEstPasOrdreVise() {
        when(signalementRepository.findPourModification("SIG-2026-0001"))
                .thenReturn(Optional.of(signalement(Statuts.Signalement.INTERVENTION_PLANIFIEE.idStatut())));

        AuthException exception = assertThrows(
                AuthException.class,
                () -> regle.verifier("SIG-2026-0001", "UTI-00001", "SRV-01"));

        assertEquals("STATUT_INCOMPATIBLE", exception.getCode());
    }

    private static Signalement signalement(String idStatut) {
        return new Signalement(
                "SIG-2026-0001",
                "Objet",
                "Description",
                "Centre",
                null,
                null,
                LocalDate.of(2026, 12, 10),
                LocalDateTime.of(2026, 12, 10, 9, 0),
                idStatut,
                "FKT-1",
                "SRV-01",
                "LETTRE",
                "UTI-00001");
    }
}
