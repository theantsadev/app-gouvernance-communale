package com.commune.app.signalement.service;

import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.dto.SignalementSuiviResponse;
import com.commune.app.socle.entity.HistoriqueAction;
import com.commune.app.socle.entity.Utilisateur;
import com.commune.app.socle.repository.HistoriqueActionRepository;
import com.commune.app.socle.repository.UtilisateurRepository;
import com.commune.app.socle.service.ReferentielService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SignalementSuiviService {

    private static final Map<String, String> LIBELLES_ACTIONS = Map.ofEntries(
            Map.entry("CREER", "Enregistré"),
            Map.entry("QUALIFIER", "Qualifié"),
            Map.entry("ETABLIR_DEVIS", "Devis établi"),
            Map.entry("REFUSER_DEVIS", "Devis refusé"),
            Map.entry("AUTORISER_DEPENSE", "Dépense autorisée"),
            Map.entry("ANNULER", "Mise en attente"),
            Map.entry("PLANIFIER_INTERVENTION_SIGNALEMENT", "Intervention planifiée"),
            Map.entry("VISER_ORDRE_MISSION", "Ordre de mission visé"),
            Map.entry("REALISER_INTERVENTION", "Intervention réalisée"),
            Map.entry("CLOTURER", "Clôturé"));

    private final SignalementService signalementService;
    private final HistoriqueActionRepository historiqueActionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ReferentielService referentielService;

    public SignalementSuiviService(
            SignalementService signalementService,
            HistoriqueActionRepository historiqueActionRepository,
            UtilisateurRepository utilisateurRepository,
            ReferentielService referentielService) {
        this.signalementService = signalementService;
        this.historiqueActionRepository = historiqueActionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.referentielService = referentielService;
    }

    @Transactional(readOnly = true)
    public List<SignalementSuiviResponse> listerSuivi(String idSignalement, String idServiceUtilisateur) {
        signalementService.chargerSignalementDuPerimetre(idSignalement, idServiceUtilisateur);
        List<HistoriqueAction> historique = historiqueActionRepository
                .findByTypeObjetAndIdObjetOrderByDateActionAscIdActionAsc(
                        TypeObjet.SIGNALEMENT.name(),
                        idSignalement);

        Map<String, String> libellesStatuts = historique.stream()
                .flatMap(action -> Stream.of(
                        action.getIdStatutAvant(),
                        action.getIdStatutApres()))
                .filter(idStatut -> idStatut != null && !idStatut.isBlank())
                .distinct()
                .collect(Collectors.toMap(
                        Function.identity(),
                        idStatut -> referentielService.findStatut(idStatut).getLibelle()));

        Set<String> idsAuteurs = historique.stream()
                .map(HistoriqueAction::getIdUtilisateur)
                .collect(Collectors.toSet());
        Map<String, Utilisateur> auteurs = new HashMap<>();
        utilisateurRepository.findAllById(idsAuteurs)
                .forEach(utilisateur -> auteurs.put(utilisateur.getIdUtilisateur(), utilisateur));

        return historique.stream()
                .map(action -> versResponse(action, libellesStatuts, auteurs))
                .toList();
    }

    private SignalementSuiviResponse versResponse(
            HistoriqueAction action,
            Map<String, String> libellesStatuts,
            Map<String, Utilisateur> auteurs) {
        Utilisateur auteur = auteurs.get(action.getIdUtilisateur());
        if (auteur == null) {
            throw new IllegalStateException("Auteur absent de l'historique : " + action.getIdUtilisateur());
        }
        String motif = action.getMotif();
        if (motif == null || motif.isBlank()) {
            motif = action.getDetails();
        }

        return new SignalementSuiviResponse(
                action.getIdAction(),
                action.getDateAction(),
                action.getAction(),
                LIBELLES_ACTIONS.getOrDefault(action.getAction(), action.getAction()),
                action.getIdStatutAvant(),
                libelleStatut(action.getIdStatutAvant(), libellesStatuts),
                action.getIdStatutApres(),
                libelleStatut(action.getIdStatutApres(), libellesStatuts),
                auteur.getPrenom() + " " + auteur.getNom(),
                motif);
    }

    private String libelleStatut(String idStatut, Map<String, String> libellesStatuts) {
        if (idStatut == null) {
            return null;
        }
        String libelle = libellesStatuts.get(idStatut);
        if (libelle == null) {
            throw new IllegalStateException("Statut absent de l'historique : " + idStatut);
        }
        return libelle;
    }
}
