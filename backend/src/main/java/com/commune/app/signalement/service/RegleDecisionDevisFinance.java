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

// Métier : décision de la Finance sur un devis déjà validé par le maire (SIG-015).
@Component
public class RegleDecisionDevisFinance implements RegleDecision {

    private static final String ACTION_DECIDER = "DECIDER_FINANCE";
    private static final String ACTION_AUTORISER_DEPENSE = "AUTORISER_DEPENSE";
    private static final String ACTION_ANNULER = "ANNULER";

    private final DevisRepository devisRepository;
    private final SignalementRepository signalementRepository;
    private final HistoriqueActionService historiqueActionService;

    public RegleDecisionDevisFinance(
            DevisRepository devisRepository,
            SignalementRepository signalementRepository,
            HistoriqueActionService historiqueActionService) {
        this.devisRepository = devisRepository;
        this.signalementRepository = signalementRepository;
        this.historiqueActionService = historiqueActionService;
    }

    @Override
    public TypeDecision typeDecision() {
        return TypeDecision.DECISION_DEVIS_FINANCE;
    }

    @Override
    public void appliquer(String idObjet, ResultatDecision resultat, String motif, String idUtilisateur) {
        // Base : verrouille le devis puis le signalement (même ordre que la décision du maire, sans interblocage).
        Devis devis = devisRepository.findPourModification(idObjet)
                .orElseThrow(AuthException::devisIntrouvable);

        // Métier : contrôle complexe, la Finance ne décide qu'après la validation du maire.
        if (!Statuts.Devis.VALIDE.idStatut().equals(devis.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "Le devis doit être validé par le maire avant la décision de la Finance.");
        }

        Signalement signalement = signalementRepository.findPourModification(devis.getIdSignalement())
                .orElseThrow(AuthException::signalementIntrouvable);

        if (!Statuts.Signalement.DEVIS_EN_VALIDATION.idStatut().equals(signalement.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "Le signalement n'est pas en attente de la décision de la Finance.");
        }

        // Métier : le devis garde son statut « Validé » ; la décision est tracée dans l'historique.
        historiqueActionService.enregistrer(
                TypeObjet.DEVIS.name(), idObjet, ACTION_DECIDER, motif, idUtilisateur,
                devis.getIdStatut(), devis.getIdStatut());

        // Métier : favorable = Dépense autorisée, défavorable = En attente.
        boolean favorable = resultat == ResultatDecision.FAVORABLE;
        String idStatutAvant = signalement.getIdStatut();
        String idStatutApres = favorable
                ? Statuts.Signalement.DEPENSE_AUTORISEE.idStatut()
                : Statuts.Signalement.EN_ATTENTE.idStatut();
        signalement.changerStatut(idStatutApres, Temps.maintenant());

        signalementRepository.save(signalement);
        historiqueActionService.enregistrer(
                TypeObjet.SIGNALEMENT.name(), signalement.getIdSignalement(),
                favorable ? ACTION_AUTORISER_DEPENSE : ACTION_ANNULER, motif, idUtilisateur,
                idStatutAvant, idStatutApres);
    }
}