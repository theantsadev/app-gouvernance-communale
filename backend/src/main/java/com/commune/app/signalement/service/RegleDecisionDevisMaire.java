package com.commune.app.signalement.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.ResultatDecision;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeDecision;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.entity.Devis;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.DevisRepository;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.service.HistoriqueActionService;
import com.commune.app.socle.service.RegleDecision;

import org.springframework.stereotype.Component;

// Métier : décision du maire sur un devis (SIG-014).
@Component
public class RegleDecisionDevisMaire implements RegleDecision {

    private static final String ACTION_DECIDER = "DECIDER_MAIRE";
    private static final String ACTION_REFUSER_DEVIS = "REFUSER_DEVIS";

    private final DevisRepository devisRepository;
    private final SignalementRepository signalementRepository;
    private final HistoriqueActionService historiqueActionService;

    public RegleDecisionDevisMaire(
            DevisRepository devisRepository,
            SignalementRepository signalementRepository,
            HistoriqueActionService historiqueActionService) {
        this.devisRepository = devisRepository;
        this.signalementRepository = signalementRepository;
        this.historiqueActionService = historiqueActionService;
    }

    @Override
    public TypeDecision typeDecision() {
        return TypeDecision.DECISION_DEVIS_MAIRE;
    }

    @Override
    public void appliquer(String idObjet, ResultatDecision resultat, String motif, String idUtilisateur) {
        // Base : verrouille le devis jusqu'à la fin de la transaction (deux décisions simultanées impossibles).
        Devis devis = devisRepository.findPourModification(idObjet)
                .orElseThrow(AuthException::devisIntrouvable);

        // Métier : contrôle complexe, le devis doit attendre la décision du maire.
        if (!Statuts.Devis.SOUMIS_AU_MAIRE.idStatut().equals(devis.getIdStatut())) {
            throw AuthException.statutIncompatible("Le devis n'est pas en attente de la décision du maire.");
        }

        // Métier : favorable = Validé, défavorable = Refusé.
        String idStatutAvant = devis.getIdStatut();
        String idStatutApres = resultat == ResultatDecision.FAVORABLE
                ? Statuts.Devis.VALIDE.idStatut()
                : Statuts.Devis.REFUSE.idStatut();
        devis.changerStatut(idStatutApres);
        devisRepository.save(devis);
        historiqueActionService.enregistrer(
                TypeObjet.DEVIS.name(), idObjet, ACTION_DECIDER, motif, idUtilisateur, idStatutAvant, idStatutApres);

        // Métier : un refus remet le signalement à « Qualifié », ce qui permet d'établir une nouvelle version du devis.
        // Un avis favorable le laisse à « Devis en validation » jusqu'à la décision de la Finance.
        if (resultat == ResultatDecision.DEFAVORABLE) {
            Signalement signalement = signalementRepository.findPourModification(devis.getIdSignalement())
                    .orElseThrow(AuthException::signalementIntrouvable);
            String idStatutSignalementAvant = signalement.getIdStatut();
            String idStatutSignalementApres = Statuts.Signalement.QUALIFIE.idStatut();
            signalement.changerStatut(idStatutSignalementApres, Temps.maintenant());
            signalementRepository.save(signalement);
            historiqueActionService.enregistrer(
                    TypeObjet.SIGNALEMENT.name(), signalement.getIdSignalement(), ACTION_REFUSER_DEVIS,
                    motif, idUtilisateur, idStatutSignalementAvant, idStatutSignalementApres);
        }
    }
}
