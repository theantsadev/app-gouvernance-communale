package com.commune.app.socle.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

import com.commune.app.commun.TypeObjet;
import com.commune.app.commun.TypeVisa;
import com.commune.app.socle.dto.VisaRequest;
import com.commune.app.socle.entity.Visa;
import com.commune.app.socle.repository.ObjetExistenceRepository;
import com.commune.app.socle.repository.VisaRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VisaServiceTest {

    @Mock
    private VisaRepository visaRepository;

    @Mock
    private ObjetExistenceRepository objetExistenceRepository;

    @Mock
    private PieceJointeService pieceJointeService;

    @Mock
    private RegleVisa regleVisa;

    private VisaService visaService;

    @BeforeEach
    void preparer() {
        when(regleVisa.typeVisa()).thenReturn(TypeVisa.VISA_FKT_DESCENTE);
        visaService = new VisaService(
                visaRepository,
                objetExistenceRepository,
                pieceJointeService,
                List.of(regleVisa));
    }

    @Test
    void verifieAvantEtAppliqueApresAvoirEnregistreLeVisa() {
        when(objetExistenceRepository.existe(TypeObjet.DESCENTE, "DSC-00001")).thenReturn(true);
        when(visaRepository.existsByTypeObjetAndIdObjetAndTypeVisa(
                "DESCENTE", "DSC-00001", "VISA_FKT_DESCENTE")).thenReturn(false);
        when(visaRepository.genererId()).thenReturn("VIS-00001");
        when(visaRepository.saveAndFlush(any(Visa.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        visaService.enregistrerVisa(
                new VisaRequest(
                        "VISA_FKT_DESCENTE",
                        "DSC-00001",
                        "Rakoto Jean",
                        "Chef FKT",
                        null,
                        "ELECTRONIQUE"),
                null,
                "UTI-00001");

        InOrder ordre = inOrder(regleVisa, visaRepository);
        ordre.verify(regleVisa).verifier("DSC-00001");
        ordre.verify(visaRepository).saveAndFlush(any(Visa.class));
        ordre.verify(regleVisa).appliquer("DSC-00001", "UTI-00001");
    }
}
