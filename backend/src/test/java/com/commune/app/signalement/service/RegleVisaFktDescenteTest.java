package com.commune.app.signalement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.MoyenTransport;
import com.commune.app.commun.Statuts;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Descente;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.entity.OrdreMission;
import com.commune.app.socle.entity.ServiceCommunal;
import com.commune.app.socle.repository.DescenteRepository;
import com.commune.app.socle.repository.InterventionRepository;
import com.commune.app.socle.repository.OrdreMissionRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegleVisaFktDescenteTest {

    @Mock
    private DescenteRepository descenteRepository;

    @Mock
    private OrdreMissionRepository ordreMissionRepository;

    @Mock
    private InterventionRepository interventionRepository;

    @Mock
    private SignalementRepository signalementRepository;

    @Mock
    private HistoriqueActionService historiqueActionService;

    private RegleVisaFktDescente regle;

    @BeforeEach
    void preparer() {
        regle = new RegleVisaFktDescente(
                descenteRepository,
                ordreMissionRepository,
                interventionRepository,
                signalementRepository,
                historiqueActionService);
    }

    @Test
    void verifierPuisAppliquerRealiseLInterventionEtLeSignalement() {
        Descente descente = descente();
        OrdreMission ordre = ordreMission();
        Agent agent = agent();
        Intervention intervention = intervention(Statuts.Intervention.EN_COURS.idStatut(), Set.of(agent));
        Signalement signalement = signalement();
        when(descenteRepository.findById("DSC-00001")).thenReturn(Optional.of(descente));
        when(ordreMissionRepository.findPourModification("ORM-2026-0001")).thenReturn(Optional.of(ordre));
        when(interventionRepository.findPourModification("INT-00001")).thenReturn(Optional.of(intervention));
        when(signalementRepository.findPourModification("SIG-2026-0001"))
                .thenReturn(Optional.of(signalement));

        regle.verifier("DSC-00001");
        regle.appliquer("DSC-00001", "UTI-00001");

        assertEquals(Statuts.Intervention.REALISEE.idStatut(), intervention.getIdStatut());
        assertEquals(Statuts.Signalement.INTERVENTION_REALISEE.idStatut(), signalement.getIdStatut());
        verify(interventionRepository).save(intervention);
        verify(signalementRepository).save(signalement);
        verify(historiqueActionService).enregistrer(
                "INTERVENTION",
                "INT-00001",
                "REALISER",
                null,
                "UTI-00001",
                Statuts.Intervention.EN_COURS.idStatut(),
                Statuts.Intervention.REALISEE.idStatut());
        verify(historiqueActionService).enregistrer(
                "SIGNALEMENT",
                "SIG-2026-0001",
                "REALISER_INTERVENTION",
                null,
                "UTI-00001",
                Statuts.Signalement.ORDRE_MISSION_VISE.idStatut(),
                Statuts.Signalement.INTERVENTION_REALISEE.idStatut());
    }

    @Test
    void refuseLeVisaSiLOrdreDeMissionNestPasVise() {
        when(descenteRepository.findById("DSC-00001")).thenReturn(Optional.of(descente()));
        when(ordreMissionRepository.findPourModification("ORM-2026-0001"))
                .thenReturn(Optional.of(ordreMission(Statuts.OrdreMission.ETABLI.idStatut())));

        AuthException exception = assertThrows(
                AuthException.class,
                () -> regle.verifier("DSC-00001"));

        assertEquals("STATUT_INCOMPATIBLE", exception.getCode());
        verifyNoInteractions(signalementRepository, historiqueActionService);
    }

    private static Descente descente() {
        return new Descente(
                "DSC-00001",
                "MISSION",
                "Centre",
                LocalDate.of(2026, 12, 12),
                null,
                null,
                null,
                "ORM-2026-0001",
                Set.of("AGT-00001"),
                "UTI-00001");
    }

    private static OrdreMission ordreMission() {
        return ordreMission(Statuts.OrdreMission.VISE.idStatut());
    }

    private static OrdreMission ordreMission(String idStatut) {
        return new OrdreMission(
                "ORM-2026-0001",
                "Andranonahoatra",
                "Travaux",
                MoyenTransport.TERRE,
                LocalDate.of(2026, 12, 12),
                idStatut,
                "INT-00001",
                "UTI-00001",
                "UTI-00001");
    }

    private static Agent agent() {
        return new Agent(
                "AGT-00001",
                "MAT-00001",
                "Rakoto",
                "Jean",
                "Agent",
                null,
                new ServiceCommunal("SRV-01", "Service", null),
                null);
    }

    private static Intervention intervention(String idStatut, Set<Agent> agents) {
        return new Intervention(
                "INT-00001",
                "SIGNALEMENT",
                "SIG-2026-0001",
                LocalDate.of(2026, 12, 12),
                idStatut,
                "UTI-00001",
                agents);
    }

    private static Signalement signalement() {
        return new Signalement(
                "SIG-2026-0001",
                "Réparer la rue",
                "Description",
                "Centre",
                null,
                null,
                LocalDate.of(2026, 12, 10),
                LocalDateTime.of(2026, 12, 10, 9, 0),
                Statuts.Signalement.ORDRE_MISSION_VISE.idStatut(),
                "FKT-1",
                "SRV-01",
                "LETTRE",
                "UTI-00001");
    }
}
