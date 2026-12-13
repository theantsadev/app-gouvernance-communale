package com.commune.app.socle.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.ModeSaisie;
import com.commune.app.commun.Temps;
import com.commune.app.commun.TypeObjet;
import com.commune.app.commun.TypeVisa;
import com.commune.app.socle.dto.VisaRequest;
import com.commune.app.socle.dto.VisaResponse;
import com.commune.app.socle.entity.Visa;
import com.commune.app.socle.repository.ObjetExistenceRepository;
import com.commune.app.socle.repository.VisaRepository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;


@Service
public class VisaService {

    private static final String CATEGORIE_VISA_PAPIER = "Visa papier";

    private final VisaRepository visaRepository;
    private final ObjetExistenceRepository objetExistenceRepository;
    private final PieceJointeService pieceJointeService;
    private final List<RegleVisa> regles;

   

    public VisaService(
            VisaRepository visaRepository,
            ObjetExistenceRepository objetExistenceRepository,
            PieceJointeService pieceJointeService,
            List<RegleVisa> regles
         ) {
        this.visaRepository = visaRepository;
        this.objetExistenceRepository = objetExistenceRepository;
        this.pieceJointeService = pieceJointeService;
        this.regles = regles;
    }

    @Transactional
    public VisaResponse enregistrerVisa(VisaRequest requete, MultipartFile fichier, String idUtilisateur) {
        // Métier : contrôle unitaire des champs.
        requete.valider();
        VisaRequest donnees = requete.normalisee();
        TypeVisa typeVisa = TypeVisa.depuis(donnees.typeVisa());
        ModeSaisie mode = ModeSaisie.depuis(donnees.mode());
        TypeObjet typeObjet = typeVisa.typeObjet();

        // Métier : contrôle complexe, un visa papier exige son scan.
        if (mode == ModeSaisie.PAPIER && (fichier == null || fichier.isEmpty())) {
            throw AuthException.formulaire("Le scan du visa papier est obligatoire.", "fichier");
        }

        // Métier : contrôle complexe, l'objet visé doit exister et ne pas avoir déjà ce visa.
        if (!objetExistenceRepository.existe(typeObjet, donnees.idObjet())) {
            throw AuthException.objetIntrouvable();
        }
        if (visaRepository.existsByTypeObjetAndIdObjetAndTypeVisa(
                typeObjet.name(), donnees.idObjet(), typeVisa.name())) {
            throw AuthException.visaDejaEnregistre();
        }

        RegleVisa regle = regles.stream()
                .filter(candidate -> candidate.typeVisa() == typeVisa)
                .findFirst()
                .orElseThrow(() -> AuthException.formulaire(
                        "Ce type de visa n'est pas encore pris en charge.",
                        "typeVisa"));
        regle.verifier(donnees.idObjet());

        LocalDateTime dateParDefaut = Temps.maintenant();
        LocalDateTime dateSaisie = requete.dateVisaAnalysee();
        Visa visa = new Visa(
                visaRepository.genererId(),
                typeObjet.name(),
                donnees.idObjet(),
                typeVisa.name(),
                donnees.signataireNom(),
                donnees.signataireFonction(),
                dateSaisie != null ? dateSaisie : dateParDefaut,
                mode.name(),
                idUtilisateur);

        // Base : enregistre le visa avant d'y rattacher son scan.
        visaRepository.saveAndFlush(visa);

        // Métier : applique les effets du visa après son enregistrement, dans la même transaction.
        regle.appliquer(donnees.idObjet(), idUtilisateur);

        // Métier : en mode papier, le scan est rattaché au visa dans la même transaction.
        if (mode == ModeSaisie.PAPIER) {
            pieceJointeService.ajouterPieceJointe(
                    TypeObjet.VISA.name(),
                    visa.getIdVisa(),
                    CATEGORIE_VISA_PAPIER,
                    fichier,
                    idUtilisateur);
        }

        return VisaResponse.fromEntity(visa);
    }

    // Métier : liste les visas d'un objet, du plus ancien au plus récent.
    @Transactional(readOnly = true)
    public List<VisaResponse> listerVisas(String typeObjet, String idObjet) {
        TypeObjet type = TypeObjet.depuis(typeObjet);
        return visaRepository.findByTypeObjetAndIdObjetOrderByDateVisaAsc(type.name(), idObjet)
                .stream()
                .map(VisaResponse::fromEntity)
                .toList();
    }
}