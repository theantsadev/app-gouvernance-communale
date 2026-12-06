package com.commune.app.signalement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.commune.app.commun.ResultatDecision;
import com.commune.app.commun.Statuts;
import com.commune.app.signalement.entity.Devis;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.DevisRepository;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegleDecisionDevisMaireTest {

    @Mock
    private DevisRepository devisRepository;

    @Mock
    private SignalementRepository signalementRepository;

    @Mock
    private HistoriqueActionService historiqueActionService;

    private RegleDecisionDevisMaire regle;

    @BeforeEach
    void preparer() {
        regle = new RegleDecisionDevisMaire(
                devisRepository,
                signalementRepository,
                historiqueActionService);
    }

    @Test
    void uneDecisionFavorableValideLeDevisEtEnregistreLeMotifDansLHistorique() {
        Devis devis = devisEnAttente("SIG-00001");
        when(devisRepository.findPourModification("DEV-00001")).thenReturn(Optional.of(devis));

        regle.appliquer("DEV-00001", ResultatDecision.FAVORABLE, "Montant acceptable", "UTI-00001");

        assertEquals(Statuts.Devis.VALIDE.idStatut(), devis.getIdStatut());
        verify(devisRepository).save(devis);
        verify(historiqueActionService).enregistrer(
                "DEVIS",
                "DEV-00001",
                "DECIDER_MAIRE",
                "Montant acceptable",
                "UTI-00001",
                Statuts.Devis.SOUMIS_AU_MAIRE.idStatut(),
                Statuts.Devis.VALIDE.idStatut());
        verifyNoInteractions(signalementRepository);
    }

    @Test
    void uneDecisionDefavorableRefuseLeDevisEtRequalifieLeSignalement() {
        Devis devis = devisEnAttente("SIG-00001");
        Signalement signalement = new Signalement(
                "SIG-00001",
                "Réparer la rue",
                "Description",
                "Centre",
                null,
                null,
                LocalDate.of(2026, 12, 1),
                LocalDateTime.of(2026, 12, 1, 9, 0),
                Statuts.Signalement.DEVIS_EN_VALIDATION.idStatut(),
                "FKT-1",
                "ST",
                "LETTRE",
                "UTI-00001");
        when(devisRepository.findPourModification("DEV-00001")).thenReturn(Optional.of(devis));
        when(signalementRepository.findPourModification("SIG-00001")).thenReturn(Optional.of(signalement));

        regle.appliquer("DEV-00001", ResultatDecision.DEFAVORABLE, "Devis trop élevé", "UTI-00002");

        assertEquals(Statuts.Devis.REFUSE.idStatut(), devis.getIdStatut());
        assertEquals(Statuts.Signalement.QUALIFIE.idStatut(), signalement.getIdStatut());
        verify(signalementRepository).save(signalement);
        verify(historiqueActionService).enregistrer(
                "DEVIS",
                "DEV-00001",
                "DECIDER_MAIRE",
                "Devis trop élevé",
                "UTI-00002",
                Statuts.Devis.SOUMIS_AU_MAIRE.idStatut(),
                Statuts.Devis.REFUSE.idStatut());
        verify(historiqueActionService).enregistrer(
                "SIGNALEMENT",
                "SIG-00001",
                "REFUSER_DEVIS",
                "Devis trop élevé",
                "UTI-00002",
                Statuts.Signalement.DEVIS_EN_VALIDATION.idStatut(),
                Statuts.Signalement.QUALIFIE.idStatut());
    }

    private static Devis devisEnAttente(String idSignalement) {
        return new Devis(
                "DEV-00001",
                1,
                LocalDateTime.of(2026, 12, 1, 8, 0),
                Statuts.Devis.SOUMIS_AU_MAIRE.idStatut(),
                idSignalement,
                "UTI-00001",
                List.of());
    }
}
