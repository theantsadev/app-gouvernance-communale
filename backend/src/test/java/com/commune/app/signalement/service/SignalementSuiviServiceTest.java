package com.commune.app.signalement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.commune.app.socle.entity.HistoriqueAction;
import com.commune.app.socle.entity.Statut;
import com.commune.app.socle.entity.Utilisateur;
import com.commune.app.socle.repository.HistoriqueActionRepository;
import com.commune.app.socle.repository.UtilisateurRepository;
import com.commune.app.socle.service.ReferentielService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SignalementSuiviServiceTest {

    @Mock
    private SignalementService signalementService;

    @Mock
    private HistoriqueActionRepository historiqueActionRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private ReferentielService referentielService;

    private SignalementSuiviService suiviService;

    @BeforeEach
    void preparer() {
        suiviService = new SignalementSuiviService(
                signalementService,
                historiqueActionRepository,
                utilisateurRepository,
                referentielService);
    }

    @Test
    void ajouteLibellesStatutsAuteurEtMotifAuSuivi() {
        HistoriqueAction action = new HistoriqueAction(
                "HAC-1",
                LocalDateTime.of(2027, 1, 2, 10, 30),
                "SIGNALEMENT",
                "SIG-1",
                "AUTORISER_DEPENSE",
                "Budget validé",
                "UTI-1",
                "SIGNALEMENT_40",
                "SIGNALEMENT_30");
        Utilisateur auteur = mock(Utilisateur.class);
        when(auteur.getIdUtilisateur()).thenReturn("UTI-1");
        when(auteur.getPrenom()).thenReturn("Soa");
        when(auteur.getNom()).thenReturn("Ranaivo");
        when(historiqueActionRepository.findByTypeObjetAndIdObjetOrderByDateActionAscIdActionAsc(
                "SIGNALEMENT",
                "SIG-1")).thenReturn(List.of(action));
        when(utilisateurRepository.findAllById(Set.of("UTI-1"))).thenReturn(List.of(auteur));
        when(referentielService.findStatut("SIGNALEMENT_30"))
                .thenReturn(new Statut("SIGNALEMENT", 30, "Devis en validation", null, true));
        when(referentielService.findStatut("SIGNALEMENT_40"))
                .thenReturn(new Statut("SIGNALEMENT", 40, "Dépense autorisée", null, true));

        var resultat = suiviService.listerSuivi("SIG-1", "EHA");

        assertEquals(1, resultat.size());
        assertEquals("Dépense autorisée", resultat.get(0).libelleAction());
        assertEquals("Devis en validation", resultat.get(0).libelleStatutAvant());
        assertEquals("Dépense autorisée", resultat.get(0).libelleStatutApres());
        assertEquals("Soa Ranaivo", resultat.get(0).nomAuteur());
        assertEquals("Budget validé", resultat.get(0).motif());
        verify(signalementService).chargerSignalementDuPerimetre("SIG-1", "EHA");
    }
}
