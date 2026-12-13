package com.commune.app.signalement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.PointGeographique;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.dto.DemandeurRequest;
import com.commune.app.signalement.dto.SignalementRequest;
import com.commune.app.signalement.dto.SignalementResponse;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.entity.SignalementPersonne;
import com.commune.app.signalement.repository.SignalementPersonneRepository;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.entity.Canal;
import com.commune.app.socle.entity.Fkt;
import com.commune.app.socle.entity.Personne;
import com.commune.app.socle.entity.ServiceCommunal;
import com.commune.app.socle.entity.Statut;
import com.commune.app.socle.repository.PersonneRepository;
import com.commune.app.socle.repository.PointRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import com.commune.app.socle.service.ReferentielService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SignalementServiceTest {

    @Mock
    private SignalementRepository signalementRepository;

    @Mock
    private SignalementPersonneRepository signalementPersonneRepository;

    @Mock
    private PointRepository pointRepository;

    @Mock
    private PersonneRepository personneRepository;

    @Mock
    private ReferentielService referentielService;

    @Mock
    private HistoriqueActionService historiqueActionService;

    private SignalementService signalementService;

    @BeforeEach
    void preparer() {
        signalementService = new SignalementService(
                signalementRepository,
                signalementPersonneRepository,
                pointRepository,
                personneRepository,
                referentielService,
                historiqueActionService);
    }

    @Test
    void creeSignalementAvecDemandeurNouveauEtHistorique() {
        when(signalementRepository.genererId()).thenReturn("SIG-2026-0001");
        when(personneRepository.genererId()).thenReturn("PER-00001");
        when(referentielService.findFktActifOuNull("FKT-1")).thenReturn(new Fkt("FKT-1", "FKT 1"));
        when(referentielService.findServiceActif("EHA"))
                .thenReturn(new ServiceCommunal("EHA", "EHA", null));
        when(referentielService.findCanalActif("APPEL")).thenReturn(new Canal("APPEL", "Appel"));
        when(referentielService.findStatut("SIGNALEMENT_10"))
                .thenReturn(new Statut("SIGNALEMENT", 10, "Reçu", null, true));
        when(referentielService.libelleFkt("FKT-1")).thenReturn("FKT 1");
        when(referentielService.libelleService("EHA")).thenReturn("EHA");
        when(referentielService.libelleCanal("APPEL")).thenReturn("Appel");
        when(referentielService.libelleTypeSignalement(null)).thenReturn(null);
        when(referentielService.libelleUrgence(null)).thenReturn(null);
        when(referentielService.libellesRisques(java.util.Set.of())).thenReturn(List.of());
        when(personneRepository.save(any(Personne.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(signalementRepository.saveAndFlush(any(Signalement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(signalementPersonneRepository.save(any(SignalementPersonne.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SignalementResponse reponse = signalementService.creerSignalement(
                new SignalementRequest(
                        "Eau stagnante",
                        "Description du problème",
                        "Centre",
                        "12",
                        null,
                        LocalDate.of(2026, 11, 25),
                        "FKT-1",
                        "EHA",
                        "APPEL",
                        List.of(new DemandeurRequest(null, "Ranaivo", "Soa", "0340000000")),
                        new PointGeographique(-18.9137, 47.5361)),
                "UTI-1",
                "EHA");

        assertEquals("SIG-2026-0001", reponse.idSignalement());
        assertEquals("SIGNALEMENT_10", reponse.idStatut());
        assertEquals("Reçu", reponse.libelleStatut());
        assertEquals("FKT 1", reponse.libelleFkt());
        assertEquals("UTI-1", reponse.idUtilisateur());
        assertEquals("PER-00001", reponse.demandeurs().get(0).idPersonne());
        verify(signalementPersonneRepository).save(any(SignalementPersonne.class));
        verify(pointRepository).enregistrer(
                TypeObjet.SIGNALEMENT,
                "SIG-2026-0001",
                new PointGeographique(-18.9137, 47.5361));
        verify(historiqueActionService).enregistrer(
                "SIGNALEMENT",
                "SIG-2026-0001",
                "CREER",
                null,
                "UTI-1",
                null,
                "SIGNALEMENT_10");
    }

    @Test
    void refuseAuChefDeServiceDeCreerPourUnAutreService() {
        SignalementRequest requete = new SignalementRequest(
                null,
                "Description",
                null,
                null,
                null,
                LocalDate.of(2026, 11, 25),
                "FKT-1",
                "VOI",
                "LETTRE",
                List.of(),
                null);

        AuthException exception = assertThrows(
                AuthException.class,
                () -> signalementService.creerSignalement(requete, "UTI-1", "EHA"));

        assertEquals("PERMISSION_REFUSEE", exception.getCode());
        verifyNoInteractions(signalementRepository, signalementPersonneRepository, personneRepository);
    }
}
