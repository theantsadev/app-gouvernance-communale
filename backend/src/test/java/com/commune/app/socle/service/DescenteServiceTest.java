package com.commune.app.socle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.MoyenTransport;
import com.commune.app.commun.PointGeographique;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeObjet;
import com.commune.app.socle.dto.DescenteRequest;
import com.commune.app.socle.dto.DescenteResponse;
import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Descente;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.entity.OrdreMission;
import com.commune.app.socle.entity.ServiceCommunal;
import com.commune.app.socle.repository.AgentRepository;
import com.commune.app.socle.repository.DescenteRepository;
import com.commune.app.socle.repository.InterventionRepository;
import com.commune.app.socle.repository.OrdreMissionRepository;
import com.commune.app.socle.repository.PointRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DescenteServiceTest {

    @Mock
    private DescenteRepository descenteRepository;

    @Mock
    private PointRepository pointRepository;

    @Mock
    private OrdreMissionRepository ordreMissionRepository;

    @Mock
    private InterventionRepository interventionRepository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private HistoriqueActionService historiqueActionService;

    @Mock
    private RegleEnregistrementDescente regleEnregistrement;

    private DescenteService descenteService;

    @BeforeEach
    void preparer() {
        when(regleEnregistrement.typeObjet()).thenReturn(TypeObjet.SIGNALEMENT);
        descenteService = new DescenteService(
                descenteRepository,
                pointRepository,
                ordreMissionRepository,
                interventionRepository,
                agentRepository,
                historiqueActionService,
                List.of(regleEnregistrement));
    }

    @Test
    void enregistreUneDescenteDemarreLInterventionEtEnregistreLesHistoriques() {
        Agent agent = agent();
        Intervention intervention = intervention(Statuts.Intervention.PLANIFIEE.idStatut(), Set.of(agent));
        PointGeographique point = new PointGeographique(-18.9137, 47.5361);
        when(ordreMissionRepository.findPourModification("ORM-2026-0001"))
                .thenReturn(Optional.of(ordreVise()));
        when(interventionRepository.findPourModification("INT-00001"))
                .thenReturn(Optional.of(intervention));
        when(agentRepository.findAllById(List.of("AGT-00001"))).thenReturn(List.of(agent));
        when(descenteRepository.genererId()).thenReturn("DSC-00001");
        when(descenteRepository.saveAndFlush(any(Descente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DescenteResponse reponse = descenteService.enregistrerDescente(
                requete(List.of("AGT-00001"), point),
                "UTI-00001",
                "SRV-01");

        assertEquals("DSC-00001", reponse.idDescente());
        assertEquals("INT-00001", reponse.idIntervention());
        assertEquals(point, reponse.point());
        ArgumentCaptor<Descente> descenteCaptor = ArgumentCaptor.forClass(Descente.class);
        verify(descenteRepository).saveAndFlush(descenteCaptor.capture());
        assertEquals("UTI-00001", descenteCaptor.getValue().getIdUtilisateur());
        assertEquals(Statuts.Intervention.EN_COURS.idStatut(), intervention.getIdStatut());
        verify(regleEnregistrement).verifier("SIG-2026-0001", "UTI-00001", "SRV-01");
        verify(pointRepository).enregistrer(TypeObjet.DESCENTE, "DSC-00001", point);
        verify(interventionRepository).save(intervention);
        verify(historiqueActionService).enregistrer(
                TypeObjet.INTERVENTION.name(),
                "INT-00001",
                "DEMARRER",
                null,
                "UTI-00001",
                Statuts.Intervention.PLANIFIEE.idStatut(),
                Statuts.Intervention.EN_COURS.idStatut());
        verify(historiqueActionService).enregistrer(
                TypeObjet.DESCENTE.name(),
                "DSC-00001",
                "ENREGISTRER",
                null,
                "UTI-00001",
                null,
                null);
    }

    @Test
    void refuseUnOrdreQuiNestPasViseAvantTouteInsertion() {
        when(ordreMissionRepository.findPourModification("ORM-2026-0001"))
                .thenReturn(Optional.of(ordreEtabli()));

        AuthException exception = assertThrows(
                AuthException.class,
                () -> descenteService.enregistrerDescente(
                        requete(List.of("AGT-00001"), null),
                        "UTI-00001",
                        "SRV-01"));

        assertEquals("STATUT_INCOMPATIBLE", exception.getCode());
        verifyNoInteractions(descenteRepository, pointRepository, interventionRepository, agentRepository, historiqueActionService);
        verify(regleEnregistrement, never()).verifier(any(), any(), any());
    }

    @Test
    void refuseUnOrdreDeMissionIntrouvable() {
        when(ordreMissionRepository.findPourModification("ORM-2026-0001"))
                .thenReturn(Optional.empty());

        AuthException exception = assertThrows(
                AuthException.class,
                () -> descenteService.enregistrerDescente(
                        requete(List.of("AGT-00001"), null),
                        "UTI-00001",
                        "SRV-01"));

        assertEquals("ORDRE_MISSION_INTROUVABLE", exception.getCode());
        verifyNoInteractions(descenteRepository, pointRepository, interventionRepository, agentRepository, historiqueActionService);
    }

    @Test
    void refuseUneDateAvantEmissionEtUnAgentHorsIntervention() {
        when(ordreMissionRepository.findPourModification("ORM-2026-0001"))
                .thenReturn(Optional.of(ordreVise()));
        when(interventionRepository.findPourModification("INT-00001"))
                .thenReturn(Optional.of(intervention(Statuts.Intervention.EN_COURS.idStatut(), Set.of())));

        AuthException exceptionDate = assertThrows(
                AuthException.class,
                () -> descenteService.enregistrerDescente(
                        new DescenteRequest(
                                "ORM-2026-0001",
                                "Centre",
                                LocalDate.of(2026, 12, 11).toString(),
                                null,
                                null,
                                null,
                                List.of("AGT-00001"),
                                null),
                        "UTI-00001",
                        "SRV-01"));
        assertEquals("dateDescente", exceptionDate.getChamp());

        AuthException exceptionAgent = assertThrows(
                AuthException.class,
                () -> descenteService.enregistrerDescente(
                        requete(List.of("AGT-00001"), null),
                        "UTI-00001",
                        "SRV-01"));
        assertEquals("idAgents", exceptionAgent.getChamp());
        verify(regleEnregistrement, never()).verifier(any(), any(), any());
        verifyNoInteractions(descenteRepository, pointRepository, agentRepository, historiqueActionService);
    }

    private static DescenteRequest requete(List<String> idAgents, PointGeographique point) {
        return new DescenteRequest(
                "ORM-2026-0001",
                "Centre",
                Temps.maintenant().toLocalDate().toString(),
                "08:00",
                "09:00",
                "Visite du site",
                idAgents,
                point);
    }

    private static OrdreMission ordreVise() {
        return ordreMission(Statuts.OrdreMission.VISE.idStatut());
    }

    private static OrdreMission ordreEtabli() {
        return ordreMission(Statuts.OrdreMission.ETABLI.idStatut());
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
                TypeObjet.SIGNALEMENT.name(),
                "SIG-2026-0001",
                LocalDate.of(2026, 12, 12),
                idStatut,
                "UTI-00001",
                agents);
    }
}
