package com.commune.app.socle.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.StockageFichier;
import com.commune.app.commun.TypeFichier;
import com.commune.app.commun.TypeObjet;
import com.commune.app.socle.dto.FichierTelecharge;
import com.commune.app.socle.dto.PieceJointeResponse;
import com.commune.app.socle.entity.PieceJointe;
import com.commune.app.socle.repository.ObjetExistenceRepository;
import com.commune.app.socle.repository.PieceJointeRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PieceJointeService {

    private static final long TAILLE_MAX_OCTETS = 10L * 1024 * 1024;
    private static final int LONGUEUR_MAX_CATEGORIE = 40;

    private final PieceJointeRepository pieceJointeRepository;
    private final ObjetExistenceRepository objetExistenceRepository;
    private final StockageFichier stockageFichier;

    public PieceJointeService(
            PieceJointeRepository pieceJointeRepository,
            ObjetExistenceRepository objetExistenceRepository,
            StockageFichier stockageFichier) {
        this.pieceJointeRepository = pieceJointeRepository;
        this.objetExistenceRepository = objetExistenceRepository;
        this.stockageFichier = stockageFichier;
    }

    @Transactional
    public PieceJointeResponse ajouterPieceJointe(
            String typeObjet,
            String idObjet,
            String categorie,
            MultipartFile fichier,
            String idAuteur) {
        // Métier : contrôle unitaire des champs.
        TypeObjet type = TypeObjet.depuis(typeObjet);
        String idObjetNettoye = exiger(idObjet, 20, "L'identifiant de l'objet", "idObjet");
        String categorieNettoyee = exiger(categorie, LONGUEUR_MAX_CATEGORIE, "La catégorie", "categorie");
        if (fichier == null || fichier.isEmpty()) {
            throw AuthException.formulaire("Le fichier est obligatoire.", "fichier");
        }
        if (fichier.getSize() > TAILLE_MAX_OCTETS) {
            throw AuthException.formulaire("Le fichier dépasse la taille maximale de 10 Mo.", "fichier");
        }

        // Métier : contrôle complexe, l'objet ciblé doit exister.
        if (!objetExistenceRepository.existe(type, idObjetNettoye)) {
            throw AuthException.objetIntrouvable();
        }

        // Métier : contrôle du format réel du fichier d'après son contenu.
        byte[] contenu = lireContenu(fichier);
        TypeFichier typeFichier = TypeFichier.detecter(contenu)
                .orElseThrow(() -> AuthException.formulaire(
                        "Format non accepté : PDF, JPG ou PNG uniquement.",
                        "fichier"));

        // Métier : écrit le fichier sous un nom UUID, dans un dossier par type d'objet et par année.
        String nomStocke = UUID.randomUUID() + "." + typeFichier.extension();
        String chemin = stockageFichier.enregistrer(
                contenu,
                type.name() + "/" + LocalDate.now().getYear(),
                nomStocke);

        PieceJointe piece = new PieceJointe(
                pieceJointeRepository.genererId(),
                type.name(),
                idObjetNettoye,
                categorieNettoyee,
                nomStocke,
                nomOriginal(fichier, typeFichier),
                chemin,
                typeFichier.typeMime(),
                contenu.length,
                idAuteur);

        // Base : enregistre la pièce, et retire le fichier du disque si l'enregistrement échoue.
        try {
            pieceJointeRepository.saveAndFlush(piece);
        } catch (RuntimeException exception) {
            stockageFichier.supprimerSilencieusement(chemin);
            throw exception;
        }
        return PieceJointeResponse.fromEntity(piece);
    }

    // Métier : liste les pièces actives d'un objet.
    @Transactional(readOnly = true)
    public List<PieceJointeResponse> listerPiecesJointes(String typeObjet, String idObjet) {
        TypeObjet type = TypeObjet.depuis(typeObjet);
        return pieceJointeRepository
                .findByTypeObjetAndIdObjetAndActifTrueOrderByDateAjoutDesc(type.name(), idObjet)
                .stream()
                .map(PieceJointeResponse::fromEntity)
                .toList();
    }

    // Métier : retourne le contenu d'une pièce active avec son nom d'origine.
    @Transactional(readOnly = true)
    public FichierTelecharge telechargerPieceJointe(String idPieceJointe) {
        PieceJointe piece = chargerPieceActive(idPieceJointe);
        return new FichierTelecharge(
                stockageFichier.lire(piece.getChemin()),
                piece.getNomOriginal(),
                piece.getTypeMime());
    }

    // Métier : retire une pièce active sans supprimer le fichier (historique conservé).
    @Transactional
    public void retirerPieceJointe(String idPieceJointe) {
        PieceJointe piece = chargerPieceActive(idPieceJointe);
        piece.desactiver();

        // Base : enregistre le retrait.
        pieceJointeRepository.save(piece);
    }

    // Métier : centralise la recherche d'une pièce encore active.
    private PieceJointe chargerPieceActive(String idPieceJointe) {
        return pieceJointeRepository.findById(idPieceJointe)
                .filter(PieceJointe::isActif)
                .orElseThrow(AuthException::pieceJointeIntrouvable);
    }

    private static String exiger(String valeur, int longueurMax, String libelle, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw AuthException.formulaire(libelle + " est obligatoire.", champ);
        }
        String nettoyee = valeur.trim();
        if (nettoyee.length() > longueurMax) {
            throw AuthException.formulaire(
                    libelle + " ne doit pas dépasser " + longueurMax + " caractères.",
                    champ);
        }
        return nettoyee;
    }

    private static byte[] lireContenu(MultipartFile fichier) {
        try {
            return fichier.getBytes();
        } catch (IOException exception) {
            throw new IllegalStateException("Lecture du fichier impossible.", exception);
        }
    }

    // Métier : garde le nom d'origine sans chemin ni caractères de contrôle.
    private static String nomOriginal(MultipartFile fichier, TypeFichier typeFichier) {
        String brut = fichier.getOriginalFilename();
        if (brut != null) {
            String nom = brut.substring(Math.max(brut.lastIndexOf('/'), brut.lastIndexOf('\\')) + 1)
                    .replaceAll("\\p{Cntrl}", "")
                    .trim();
            if (!nom.isEmpty()) {
                return nom.length() > 255 ? nom.substring(0, 255) : nom;
            }
        }
        return "fichier." + typeFichier.extension();
    }
}