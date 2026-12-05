package com.commune.app.signalement.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.signalement.dto.DemandeurRequest;
import com.commune.app.signalement.dto.LibellesSignalement;
import com.commune.app.signalement.dto.PersonneResponse;
import com.commune.app.signalement.dto.QualificationRequest;
import com.commune.app.signalement.dto.SignalementRequest;
import com.commune.app.signalement.dto.SignalementResponse;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.entity.SignalementPersonne;
import com.commune.app.signalement.repository.SignalementPersonneRepository;
import com.commune.app.signalement.repository.SignalementPointRepository;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.entity.Personne;
import com.commune.app.socle.entity.Risque;
import com.commune.app.socle.entity.ServiceCommunal;
import com.commune.app.socle.entity.Statut;
import com.commune.app.socle.entity.TypeSignalement;
import com.commune.app.socle.entity.Urgence;
import com.commune.app.socle.service.HistoriqueActionService;
import com.commune.app.socle.service.ReferentielService;
import com.commune.app.socle.repository.PersonneRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SignalementService {

    private static final String ROLE_DEMANDEUR = "DEMANDEUR";
    private static final String TYPE_SIGNALEMENT = "SIGNALEMENT";
    private static final ZoneId FUSEAU_COMMUNE = ZoneId.of("Indian/Antananarivo");
    private static final int TAILLE_PAGE_PERSONNES = 20;
    private static final String ACTION_QUALIFIER = "QUALIFIER";

    private final SignalementRepository signalementRepository;
    private final SignalementPersonneRepository signalementPersonneRepository;
    private final SignalementPointRepository signalementPointRepository;
    private final PersonneRepository personneRepository;
    private final ReferentielService referentielService;
    private final HistoriqueActionService historiqueActionService;

    public SignalementService(
            SignalementRepository signalementRepository,
            SignalementPersonneRepository signalementPersonneRepository,
            SignalementPointRepository signalementPointRepository,
            PersonneRepository personneRepository,
            ReferentielService referentielService,
            HistoriqueActionService historiqueActionService) {
        this.signalementRepository = signalementRepository;
        this.signalementPersonneRepository = signalementPersonneRepository;
        this.signalementPointRepository = signalementPointRepository;
        this.personneRepository = personneRepository;
        this.referentielService = referentielService;
        this.historiqueActionService = historiqueActionService;
    }

    @Transactional
    public SignalementResponse creerSignalement(
            SignalementRequest requete,
            String idUtilisateur,
            String idServiceUtilisateur) {
        if (requete == null) {
            throw AuthException.formulaire("Les informations du signalement sont obligatoires.", null);
        }
        requete.valider();
        SignalementRequest donnees = requete.normalisee();
        if (idUtilisateur == null || idUtilisateur.isBlank()) {
            throw AuthException.permissionRefusee();
        }
        if (idServiceUtilisateur != null && !idServiceUtilisateur.equals(donnees.idService())) {
            throw AuthException.permissionRefusee();
        }

        referentielService.findFktActifOuNull(donnees.idFkt());
        ServiceCommunal service = referentielService.findServiceActif(donnees.idService());
        var canal = referentielService.findCanalActif(donnees.idCanal());

        String idStatut = Statuts.Signalement.RECU.idStatut();
        LocalDateTime dateCreation = LocalDateTime.now(FUSEAU_COMMUNE);
        Signalement signalement = new Signalement(
                signalementRepository.genererId(),
                donnees.objet(),
                donnees.description(),
                donnees.quartier(),
                donnees.lot(),
                donnees.dateLettre(),
                donnees.dateReception(),
                dateCreation,
                idStatut,
                donnees.idFkt(),
                service.getIdService(),
                canal.getIdCanal(),
                idUtilisateur);
        signalementRepository.saveAndFlush(signalement);
        if (donnees.point() != null) {
            signalementPointRepository.enregistrer(signalement.getIdSignalement(), donnees.point());
        }

        List<Personne> demandeurs = enregistrerDemandeurs(signalement, donnees.demandeurs());
        historiqueActionService.enregistrer(
                TYPE_SIGNALEMENT,
                signalement.getIdSignalement(),
                "CREER",
                null,
                idUtilisateur,
                null,
                idStatut);

        Statut statut = referentielService.findStatut(idStatut);
        return SignalementResponse.fromEntity(
                signalement,
                statut,
                libellesDe(signalement),
                donnees.point(),
                demandeurs);
    }

    @Transactional(readOnly = true)
    public List<PersonneResponse> rechercherPersonnes(String recherche) {
        if (recherche == null || recherche.trim().length() < 2) {
            throw AuthException.formulaire(
                    "Saisissez au moins deux caractères pour rechercher un demandeur.",
                    "recherche");
        }
        if (recherche.trim().length() > 100) {
            throw AuthException.formulaire(
                    "La recherche ne doit pas dépasser 100 caractères.",
                    "recherche");
        }

        String texte = recherche.trim()
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        String motif = "%" + texte + "%";
        return personneRepository.rechercher(motif, PageRequest.of(0, TAILLE_PAGE_PERSONNES))
                .stream()
                .map(PersonneResponse::fromEntity)
                .toList();
    }

    private List<Personne> enregistrerDemandeurs(
            Signalement signalement,
            List<DemandeurRequest> demandes) {
        List<Personne> demandeurs = new ArrayList<>();
        Set<String> idsPersonnes = new HashSet<>();

        for (DemandeurRequest demande : demandes) {
            Personne personne = demande.idPersonne() == null
                    ? creerPersonne(demande)
                    : personneRepository.findById(demande.idPersonne())
                            .orElseThrow(AuthException::personneIntrouvable);

            if (!idsPersonnes.add(personne.getIdPersonne())) {
                throw AuthException.formulaire(
                        "Un même demandeur ne peut pas être ajouté plusieurs fois.",
                        "demandeurs");
            }

            signalementPersonneRepository.save(new SignalementPersonne(
                    signalement.getIdSignalement(),
                    personne.getIdPersonne(),
                    ROLE_DEMANDEUR));
            demandeurs.add(personne);
        }
        return demandeurs;
    }

    private Personne creerPersonne(DemandeurRequest demande) {
        Personne personne = new Personne(
                personneRepository.genererId(),
                demande.nom(),
                demande.prenom(),
                demande.telephone());
        return personneRepository.save(personne);
    }

    // Métier : retourne un signalement, dans le périmètre du service de
    // l'utilisateur.
    @Transactional(readOnly = true)
    public SignalementResponse consulterSignalement(String idSignalement, String idServiceUtilisateur) {
        Signalement signalement = chargerSignalementDuPerimetre(idSignalement, idServiceUtilisateur);
        Statut statut = referentielService.findStatut(signalement.getIdStatut());
        List<Personne> demandeurs = personneRepository.findDemandeursDuSignalement(idSignalement);
        var point = signalementPointRepository.lire(idSignalement).orElse(null);
        return SignalementResponse.fromEntity(
                signalement,
                statut,
                libellesDe(signalement),
                point,
                demandeurs);
    }

    private LibellesSignalement libellesDe(Signalement signalement) {
        return new LibellesSignalement(
                referentielService.libelleFkt(signalement.getIdFkt()),
                referentielService.libelleService(signalement.getIdService()),
                referentielService.libelleCanal(signalement.getIdCanal()),
                referentielService.libelleTypeSignalement(signalement.getIdTypeSignalement()),
                referentielService.libelleUrgence(signalement.getIdUrgence()),
                referentielService.libellesRisques(signalement.getIdRisques()));
    }

    @Transactional
    public void qualifierSignalement(
            String idSignalement,
            QualificationRequest requete,
            String idUtilisateur,
            String idServiceUtilisateur) {
        // Métier : contrôle unitaire des champs.
        if (requete == null) {
            throw AuthException.formulaire("Les informations de qualification sont obligatoires.", null);
        }
        requete.valider();
        QualificationRequest donnees = requete.normalisee();
        if (idUtilisateur == null || idUtilisateur.isBlank()) {
            throw AuthException.permissionRefusee();
        }

        Signalement signalement = chargerSignalementDuPerimetre(idSignalement, idServiceUtilisateur);

        // Métier : contrôle complexe, le statut ne doit pas verrouiller le signalement.
        Statut statutAvant = referentielService.findStatut(signalement.getIdStatut());
        if (!statutAvant.isModifiable()) {
            throw AuthException.objetVerrouille(statutAvant.getLibelle());
        }

        // Métier : recherche du type, de l'urgence et des risques actifs.
        TypeSignalement type = referentielService.findTypeSignalementActif(donnees.idTypeSignalement());
        Urgence urgence = referentielService.findUrgenceActive(donnees.idUrgence());
        Set<Risque> risques = referentielService.findRisquesActifs(donnees.idRisques());

        // Métier : contrôle complexe, le type doit relever du service qui traite le
        // signalement.
        if (!type.getService().getIdService().equals(signalement.getIdService())) {
            throw AuthException.formulaire(
                    "Ce type de signalement ne relève pas du service qui traite ce signalement.",
                    "idTypeSignalement");
        }

        // Métier : le statut passe à Qualifié la première fois, il reste Qualifié
        // ensuite.
        String idStatutApres = Statuts.Signalement.RECU.idStatut().equals(signalement.getIdStatut())
                ? Statuts.Signalement.QUALIFIE.idStatut()
                : signalement.getIdStatut();
        signalement.qualifier(
                type.getIdTypeSignalement(),
                urgence.getIdUrgence(),
                risques.stream().map(Risque::getIdRisque).collect(Collectors.toSet()),
                idStatutApres,
                LocalDateTime.now(FUSEAU_COMMUNE));

        // Base : enregistre la qualification.
        signalementRepository.save(signalement);

        historiqueActionService.enregistrer(
                TYPE_SIGNALEMENT,
                idSignalement,
                ACTION_QUALIFIER,
                null,
                idUtilisateur,
                statutAvant.getIdStatut(),
                idStatutApres);
    }

    // Métier : centralise la recherche d'un signalement, en refusant ceux d'un
    // autre service.
    private Signalement chargerSignalementDuPerimetre(String idSignalement, String idServiceUtilisateur) {
        Signalement signalement = signalementRepository.findById(idSignalement)
                .orElseThrow(AuthException::signalementIntrouvable);
        if (idServiceUtilisateur != null && !idServiceUtilisateur.equals(signalement.getIdService())) {
            throw AuthException.permissionRefusee();
        }
        return signalement;
    }
}
