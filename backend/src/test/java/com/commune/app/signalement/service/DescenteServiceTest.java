package com.commune.app.signalement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.PointGeographique;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.Temps;
import com.commune.app.signalement.dto.DescenteRequest;
import com.commune.app.signalement.dto.DescenteResponse;
import com.commune.app.signalement.entity.Descente;
import com.commune.app.signalement.repository.DescentePointRepository;
import com.commune.app.signalement.repository.DescenteRepository;
import com.commune.app.signalement.repository.OrdreMissionDescenteRepository;
import com.commune.app.socle.repository.AgentRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DescenteServiceTest {

    @Mock
    private DescenteRepository descenteRepository;

    @Mock
    private DescentePointRepository descentePointRepository;

    @Mock
    private OrdreMissionDescenteRepository ordreMissionRepository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private HistoriqueActionService historiqueActionService;

    private DescenteService descenteService;

    @BeforeEach
    void preparer() {
        descenteService = new DescenteService(
                descenteRepository,
                descentePointRepository,
                ordreMissionRepository,
                agentRepository,
                historiqueActionService);
    }

    @Test
    void enregistreUneDescenteAvecUnOrdreViseEtUnPoint() {
        PointGeographique point = new PointGeographique(-18.9137, 47.5361);
        when(ordreMissionRepository.trouverStatutPourModification("ORM-2026-0001"))
                .thenReturn(Optional.of(Statuts.OrdreMission.VISE.idStatut()));
        when(descenteRepository.genererId()).thenReturn("DSC-00001");
        when(descenteRepository.saveAndFlush(any(Descente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DescenteResponse reponse = descenteService.enregistrerDescente(
                new DescenteRequest(
                        "MISSION",
                        "Centre",
                        Temps.maintenant().toLocalDate().toString(),
                        "08:00",
                        "09:00",
                        "Visite du site",
                        point,
                        "ORM-2026-0001",
                        List.of()),
                "UTI-00001");

        assertEquals("DSC-00001", reponse.idDescente());
        assertEquals(point, reponse.point());
        verify(descentePointRepository).enregistrer("DSC-00001", point);
        verify(historiqueActionService).enregistrer(
                "DESCENTE",
                "DSC-00001",
                "ENREGISTRER",
                null,
                "UTI-00001",
                null,
                null);
        verifyNoInteractions(agentRepository);
    }

    @Test
    void refuseUnOrdreQuiNestPasViseAvantTouteInsertion() {
        when(ordreMissionRepository.trouverStatutPourModification("ORM-2026-0001"))
                .thenReturn(Optional.of(Statuts.OrdreMission.ETABLI.idStatut()));

        AuthException exception = assertThrows(
                AuthException.class,
                () -> descenteService.enregistrerDescente(
                        new DescenteRequest(
                                "MISSION",
                                "Centre",
                                Temps.maintenant().toLocalDate().toString(),
                                null,
                                null,
                                null,
                                null,
                                "ORM-2026-0001",
                                List.of()),
                        "UTI-00001"));

        assertEquals("STATUT_INCOMPATIBLE", exception.getCode());
        verifyNoInteractions(descenteRepository, descentePointRepository, agentRepository, historiqueActionService);
    }

    @Test
    void signaleUnOrdreDeMissionIntrouvableSurLeChampCorrespondant() {
        when(ordreMissionRepository.trouverStatutPourModification("ORM-2026-0001"))
                .thenReturn(Optional.empty());

        AuthException exception = assertThrows(
                AuthException.class,
                () -> descenteService.enregistrerDescente(
                        new DescenteRequest(
                                "MISSION",
                                "Centre",
                                Temps.maintenant().toLocalDate().toString(),
                                null,
                                null,
                                null,
                                null,
                                "ORM-2026-0001",
                                List.of()),
                        "UTI-00001"));

        assertEquals("FORMULAIRE_INVALIDE", exception.getCode());
        assertEquals("idOrdreMission", exception.getChamp());
        verifyNoInteractions(descenteRepository, descentePointRepository, agentRepository, historiqueActionService);
    }
}
