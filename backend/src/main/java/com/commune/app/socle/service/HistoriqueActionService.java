package com.commune.app.socle.service;

import com.commune.app.commun.Temps;
import com.commune.app.socle.entity.HistoriqueAction;
import com.commune.app.socle.repository.HistoriqueActionRepository;
import org.springframework.stereotype.Service;

@Service
public class HistoriqueActionService {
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
                Temps.maintenant(),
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
