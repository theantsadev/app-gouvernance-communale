package com.commune.app.socle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.commune.app.socle.entity.Fkt;
import com.commune.app.socle.entity.Risque;
import com.commune.app.socle.repository.CanalRepository;
import com.commune.app.socle.repository.FktRepository;
import com.commune.app.socle.repository.RisqueRepository;
import com.commune.app.socle.repository.ServiceCommunalRepository;
import com.commune.app.socle.repository.StatutRepository;
import com.commune.app.socle.repository.TypeSignalementRepository;
import com.commune.app.socle.repository.UrgenceRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReferentielServiceTest {

    private final ServiceCommunalRepository serviceCommunalRepository = mock(ServiceCommunalRepository.class);
    private final FktRepository fktRepository = mock(FktRepository.class);
    private final CanalRepository canalRepository = mock(CanalRepository.class);
    private final TypeSignalementRepository typeSignalementRepository = mock(TypeSignalementRepository.class);
    private final UrgenceRepository urgenceRepository = mock(UrgenceRepository.class);
    private final RisqueRepository risqueRepository = mock(RisqueRepository.class);
    private final StatutRepository statutRepository = mock(StatutRepository.class);

    private ReferentielService referentielService;

    @BeforeEach
    void preparer() {
        referentielService = new ReferentielService(
                serviceCommunalRepository,
                fktRepository,
                canalRepository,
                typeSignalementRepository,
                urgenceRepository,
                risqueRepository,
                statutRepository);
    }

    @Test
    void litLeNomDuFktSansFiltrerSonEtat() {
        Fkt fkt = mock(Fkt.class);
        when(fkt.getNom()).thenReturn("Fokontany");
        when(fktRepository.findById("FKT-1")).thenReturn(Optional.of(fkt));

        assertEquals("Fokontany", referentielService.libelleFkt("FKT-1"));

        verify(fktRepository).findById("FKT-1");
    }

    @Test
    void trieLesLibellesDeRisqueEtGardeLesIdentifiantsAbsents() {
        Set<String> ids = Set.of("RIS-2", "ABSENT", "RIS-1");
        Risque risqueUn = mock(Risque.class);
        Risque risqueDeux = mock(Risque.class);
        when(risqueUn.getIdRisque()).thenReturn("RIS-1");
        when(risqueUn.getLibelle()).thenReturn("Zinc");
        when(risqueDeux.getIdRisque()).thenReturn("RIS-2");
        when(risqueDeux.getLibelle()).thenReturn("Amiante");
        when(risqueRepository.findAllById(ids)).thenReturn(List.of(risqueUn, risqueDeux));

        assertEquals(List.of("ABSENT", "Amiante", "Zinc"), referentielService.libellesRisques(ids));
    }
}
