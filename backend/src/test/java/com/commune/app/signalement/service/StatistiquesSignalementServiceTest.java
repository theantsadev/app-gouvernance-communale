package com.commune.app.signalement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.entity.Fkt;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.repository.FktRepository;
import com.commune.app.socle.repository.InterventionRepository;
import com.commune.app.socle.repository.TypeSignalementRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class StatistiquesSignalementServiceTest {

    @Mock
    private SignalementRepository signalementRepository;

    @Mock
    private SignalementService signalementService;

    @Mock
    private InterventionRepository interventionRepository;

    @Mock
    private FktRepository fktRepository;

    @Mock
    private TypeSignalementRepository typeSignalementRepository;

    private StatistiquesSignalementService statistiquesSignalementService;

    @BeforeEach
    void preparer() {
        statistiquesSignalementService = new StatistiquesSignalementService(
                signalementRepository,
                signalementService,
                interventionRepository,
                fktRepository,
                typeSignalementRepository);
    }

    @Test
    void calculeLesDelaisOuvresEtLesRepartitionsDepuisLesSignalementsFiltres() {
        LocalDate debut = LocalDate.of(2027, 1, 1);
        LocalDate fin = LocalDate.of(2027, 1, 31);
        Signalement cloture = signalement(
                "SIG-1",
                "SIGNALEMENT_80",
                "FKT-1",
                "TYPE-1",
                debut,
                LocalDate.of(2027, 1, 4));
        Signalement enAttente = signalement(
                "SIG-2",
                Statuts.Signalement.EN_ATTENTE.idStatut(),
                "FKT-1",
                null,
                LocalDate.of(2027, 1, 3),
                LocalDate.of(2027, 1, 3));
        when(signalementService.construireSpecification(
                null, null, null, null, null, null, debut, fin, "EHA"))
                .thenReturn(null);
        when(signalementRepository.findAll(
                org.mockito.ArgumentMatchers.<Specification<Signalement>>isNull()))
                .thenReturn(List.of(cloture, enAttente));
        when(interventionRepository.findByTypeObjetAndIdObjetIn(
                eq(TypeObjet.SIGNALEMENT.name()),
                eq(Set.of("SIG-1", "SIG-2"))))
                .thenReturn(List.of(
                        intervention("INT-1", "SIG-1", Statuts.Intervention.PLANIFIEE.idStatut()),
                        intervention("INT-2", "SIG-2", Statuts.Intervention.REALISEE.idStatut())));
        when(fktRepository.findAllById(Set.of("FKT-1"))).thenReturn(List.of(new Fkt("FKT-1", "Centre")));
        when(typeSignalementRepository.findAllById(Set.of("TYPE-1"))).thenReturn(List.of());

        var resultat = statistiquesSignalementService.calculer(
                debut, fin, null, null, null, "EHA");

        assertEquals(2, resultat.nombreSignalements());
        assertEquals(1, resultat.nombreClotures());
        assertEquals(0, resultat.nombreEnCours());
        assertEquals(1, resultat.nombreEnAttente());
        assertEquals(1, resultat.delaiMoyenJoursOuvres().doubleValue());
        assertEquals("Centre", resultat.signalementsParFkt().get(0).libelle());
        assertEquals("SANS_TYPE", resultat.signalementsParType().get(0).id());
        assertEquals("S1", resultat.delaisParSemaine().get(0).periode());
        assertEquals("EN_ATTENTE", resultat.interventionsParEtat().get(0).id());
        assertEquals(1, resultat.interventionsParEtat().get(0).nombre());
        verify(signalementService).construireSpecification(
                null, null, null, null, null, null, debut, fin, "EHA");
    }

    @Test
    void refuseUnePeriodeIncoherenteAvantTouteLectureEnBase() {
        assertThrows(
                AuthException.class,
                () -> statistiquesSignalementService.calculer(
                        LocalDate.of(2027, 1, 31),
                        LocalDate.of(2027, 1, 1),
                        null,
                        null,
                        null,
                        "EHA"));

        verifyNoInteractions(
                signalementRepository,
                signalementService,
                interventionRepository,
                fktRepository,
                typeSignalementRepository);
    }

    private Signalement signalement(
            String id,
            String statut,
            String idFkt,
            String idType,
            LocalDate dateReception,
            LocalDate dateModification) {
        Signalement signalement = new Signalement(
                id,
                "Objet",
                "Description",
                null,
                null,
                null,
                dateReception,
                dateModification.atStartOfDay(),
                statut,
                idFkt,
                "EHA",
                "LETTRE",
                "UTI-1");
        if (idType != null) {
            signalement.qualifier(idType, null, Set.of(), statut, dateModification.atStartOfDay());
        }
        return signalement;
    }

    private Intervention intervention(String id, String idSignalement, String statut) {
        return new Intervention(
                id,
                TypeObjet.SIGNALEMENT.name(),
                idSignalement,
                LocalDate.of(2027, 1, 10),
                statut,
                "UTI-1",
                Set.of());
    }
}
