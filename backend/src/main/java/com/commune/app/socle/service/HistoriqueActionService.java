package com.commune.app.socle.service;

import com.commune.app.socle.entity.HistoriqueAction;
import com.commune.app.socle.repository.HistoriqueActionRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.stereotype.Service;

@Service
public class HistoriqueActionService {

    private static final ZoneId FUSEAU_COMMUNE = ZoneId.of("Indian/Antananarivo");

    private final HistoriqueActionRepository historiqueActionRepository;

    public HistoriqueActionService(HistoriqueActionRepository historiqueActionRepository) {
        this.historiqueActionRepository = historiqueActionRepository;
    }

    public void enregistrer(
            String typeObjet,
            String idObjet,
            String action,
            String details,
            String idUtilisateur,
            String idStatutAvant,
            String idStatutApres) {
        HistoriqueAction historique = new HistoriqueAction(
                historiqueActionRepository.genererId(),
                LocalDateTime.now(FUSEAU_COMMUNE),
                typeObjet,
                idObjet,
                action,
                details,
                idUtilisateur,
                idStatutApres,
                idStatutAvant);
        historiqueActionRepository.save(historique);
    }
}
