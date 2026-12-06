package com.commune.app.signalement.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.dto.DevisLigneRequest;
import com.commune.app.signalement.dto.DevisRequest;
import com.commune.app.signalement.dto.DevisResponse;
import com.commune.app.signalement.entity.Devis;
import com.commune.app.signalement.entity.DevisLigne;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.DevisRepository;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.entity.Statut;
import com.commune.app.socle.service.HistoriqueActionService;
import com.commune.app.socle.service.ReferentielService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DevisService {

    private static final String ACTION_ETABLIR = "ETABLIR";
    private static final String ACTION_ETABLIR_DEVIS = "ETABLIR_DEVIS";

    private final DevisRepository devisRepository;
    private final SignalementRepository signalementRepository;
    private final ReferentielService referentielService;
    private final HistoriqueActionService historiqueActionService;

    public DevisService(
            DevisRepository devisRepository,
            SignalementRepository signalementRepository,
            ReferentielService referentielService,
            HistoriqueActionService historiqueActionService) {
        this.devisRepository = devisRepository;
        this.signalementRepository = signalementRepository;
        this.referentielService = referentielService;
        this.historiqueActionService = historiqueActionService;
    }

    @Transactional
    public DevisResponse etablirDevis(
            DevisRequest requete,
            String idUtilisateur,
            String idServiceUtilisateur) {
        // Métier : contrôle unitaire des champs.
        if (requete == null) {
            throw AuthException.formulaire("Les informations du devis sont obligatoires.", null);
        }
        requete.valider();
        DevisRequest donnees = requete.normalisee();
        if (idUtilisateur == null || idUtilisateur.isBlank()) {
            throw AuthException.permissionRefusee();
        }

        // Base : verrouille le signalement jusqu'à la fin de la transaction (deux devis
        // simultanés impossibles).
        Signalement signalement = signalementRepository.findPourModification(donnees.idSignalement())
                .orElseThrow(AuthException::signalementIntrouvable);
        if (idServiceUtilisateur != null && !idServiceUtilisateur.equals(signalement.getIdService())) {
            throw AuthException.permissionRefusee();
        }

        // Métier : contrôle complexe, le signalement doit être qualifié.
        if (!Statuts.Signalement.QUALIFIE.idStatut().equals(signalement.getIdStatut())) {
            throw AuthException.statutIncompatible(
                    "Le signalement doit être « Qualifié » pour établir un devis.");
        }

        // Métier : contrôle complexe, un nouveau devis n'est possible que si le dernier
        // est refusé.
        Optional<Devis> dernierDevis = devisRepository
                .findFirstByIdSignalementOrderByVersionDesc(signalement.getIdSignalement());
        if (dernierDevis.isPresent()
                && !Statuts.Devis.REFUSE.idStatut().equals(dernierDevis.get().getIdStatut())) {
            throw AuthException.statutIncompatible("Un devis est déjà en cours pour ce signalement.");
        }
        int version = dernierDevis.map(devis -> devis.getVersion() + 1).orElse(1);

        // Métier : crée le devis, directement soumis au maire (les montants sont
        // recalculés ici).
        List<DevisLigne> lignes = new ArrayList<>();
        for (DevisLigneRequest ligne : donnees.lignes()) {
            lignes.add(new DevisLigne(
                    devisRepository.genererIdLigne(),
                    ligne.designation(),
                    ligne.quantite(),
                    ligne.unite(),
                    ligne.prixUnitaire()));
        }
        String idStatutDevis = Statuts.Devis.SOUMIS_AU_MAIRE.idStatut();
        Devis devis = new Devis(
                devisRepository.genererId(),
                version,
                donnees.dateEtablissementAnalysee(),
                idStatutDevis,
                signalement.getIdSignalement(),
                idUtilisateur,
                lignes);

        // Métier : le signalement passe à « Devis en validation ».
        String idStatutAvant = signalement.getIdStatut();
        String idStatutApres = Statuts.Signalement.DEVIS_EN_VALIDATION.idStatut();
        signalement.changerStatut(idStatutApres, Temps.maintenant());

        // Base : enregistre le devis avec ses lignes, puis le nouveau statut du
        // signalement.
        devisRepository.save(devis);
        signalementRepository.save(signalement);

        historiqueActionService.enregistrer(
                TypeObjet.DEVIS.name(),
                devis.getIdDevis(),
                ACTION_ETABLIR,
                null,
                idUtilisateur,
                null,
                idStatutDevis);
        historiqueActionService.enregistrer(
                TypeObjet.SIGNALEMENT.name(),
                signalement.getIdSignalement(),
                ACTION_ETABLIR_DEVIS,
                null,
                idUtilisateur,
                idStatutAvant,
                idStatutApres);

        return DevisResponse.fromEntity(devis, referentielService.findStatut(idStatutDevis));
    }

    // Métier : retourne un devis, dans le périmètre du service de l'utilisateur.
    @Transactional(readOnly = true)
    public DevisResponse consulterDevis(String idDevis, String idServiceUtilisateur) {
        Devis devis = devisRepository.findById(idDevis).orElseThrow(AuthException::devisIntrouvable);
        verifierPerimetre(devis.getIdSignalement(), idServiceUtilisateur);
        return DevisResponse.fromEntity(devis, referentielService.findStatut(devis.getIdStatut()));
    }

    // Métier : liste les versions de devis d'un signalement, de la plus ancienne à
    // la plus récente.
    @Transactional(readOnly = true)
    public List<DevisResponse> listerDevis(String idSignalement, String idServiceUtilisateur) {
        verifierPerimetre(idSignalement, idServiceUtilisateur);
        return devisRepository.findByIdSignalementOrderByVersionAsc(idSignalement)
                .stream()
                .map(devis -> {
                    Statut statut = referentielService.findStatut(devis.getIdStatut());
                    return DevisResponse.fromEntity(devis, statut);
                })
                .toList();
    }

    // Métier : un chef de service n'accède qu'aux devis des signalements de son
    // service.
    private void verifierPerimetre(String idSignalement, String idServiceUtilisateur) {
        Signalement signalement = signalementRepository.findById(idSignalement)
                .orElseThrow(AuthException::signalementIntrouvable);
        if (idServiceUtilisateur != null && !idServiceUtilisateur.equals(signalement.getIdService())) {
            throw AuthException.permissionRefusee();
        }
    }
}