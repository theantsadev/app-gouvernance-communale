package com.commune.app.socle.service;

import com.commune.app.commun.AuthException;
import com.commune.app.socle.dto.InfoPersonnelle;
import com.commune.app.socle.dto.LoginRequest;
import com.commune.app.socle.dto.UtilisateurListeResponse;
import com.commune.app.socle.dto.UtilisateurRequest;
import com.commune.app.socle.dto.UtilisateurResponse;
import com.commune.app.socle.entity.Role;
import com.commune.app.socle.entity.Utilisateur;
import com.commune.app.socle.repository.UtilisateurRepository;

import java.security.SecureRandom;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;
    private static final String CARACTERES_MOT_DE_PASSE = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int LONGUEUR_MOT_DE_PASSE_TEMPORAIRE = 12;
    private final SecureRandom aleatoire = new SecureRandom();

    public UtilisateurService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            RoleService roleService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleService = roleService;
    }

    // Métier : ne révèle pas si l'e-mail existe dans la base.
    public Utilisateur findByEmail(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(AuthException::identifiantsInvalides);
    }

    // Métier: vérifie si l'e-mail est déjà utilisé par un autre utilisateur.
    public boolean existsByEmail(String email) {
        return utilisateurRepository.existsByEmail(email);
    }

    // Métier : centralise la recherche d'un utilisateur par son identifiant.
    public Utilisateur findById(String idUtilisateur) {
        return utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new IllegalStateException(
                        "L'utilisateur de la session est introuvable."));
    }

    // Métier : retourne uniquement les informations publiques de l'utilisateur.
    public UtilisateurResponse findPublicById(String idUtilisateur) {
        Utilisateur utilisateur = findById(idUtilisateur);
        return UtilisateurResponse.fromEntity(utilisateur);
    }

    @Transactional
    public UtilisateurResponse creerUtilisateur(UtilisateurRequest requete) {
        String idRole = requete.idRole();
        String idService = requete.idService();

        // Métier : contrôle unitaire des champs.
        requete.login().valider();
        requete.infoPersonnelle().valider();

        // Métier : contrôle complexe de l'e-mail unique.
        if (existsByEmail(requete.login().email())) {
            throw AuthException.formulaire(
                    "Cet e-mail est déjà utilisé.",
                    "email");
        }

        // Métier : recherche du rôle.
        Role role = roleService.findByIdRole(idRole);

        // Métier : crée l'utilisateur avec un mot de passe hashé.
        Utilisateur utilisateur = new Utilisateur(
                utilisateurRepository.genererId(),
                requete.login().email(),
                passwordEncoder.encode(requete.login().motDePasse()),
                requete.infoPersonnelle().nom(),
                requete.infoPersonnelle().prenom(),
                requete.infoPersonnelle().telephone(),
                role,
                idService);

        // Base : enregistre l'utilisateur dans la base.
        utilisateurRepository.save(utilisateur);

        return UtilisateurResponse.fromEntity(utilisateur);

    }

    // Métier : crée le premier administrateur uniquement si aucun n'existe.
    @Transactional
    public void initialiserAdministrateur(String email, String motDePasse) {
        String idRoleAdministrateur = "ADMINISTRATEUR";
        String nomAdministrateur = "Administrateur";
        String prenomAdministrateur = "Système";

        if (utilisateurRepository.existsByRole_IdRole(idRoleAdministrateur)) {
            return;
        }
        LoginRequest login = new LoginRequest(email, motDePasse);
        login.valider();
        InfoPersonnelle infoPersonnelle = new InfoPersonnelle(nomAdministrateur, prenomAdministrateur, null);
        infoPersonnelle.valider();
        UtilisateurRequest requete = new UtilisateurRequest(
                login,
                infoPersonnelle,
                idRoleAdministrateur,
                null);
        creerUtilisateur(requete);
    }

    // Métier : liste tous les comptes avec leurs informations publiques.
    @Transactional(readOnly = true)
    public List<UtilisateurListeResponse> listerUtilisateurs() {
        return utilisateurRepository.findAllByOrderByNomAscPrenomAsc()
                .stream()
                .map(UtilisateurListeResponse::fromEntity)
                .toList();
    }

    // Métier : désactive un compte actif, sans jamais le supprimer.
    @Transactional
    public void desactiverUtilisateur(String idUtilisateur, String idUtilisateurConnecte) {
        // Métier : contrôle complexe, un administrateur ne peut pas se verrouiller
        // lui-même.
        if (idUtilisateur.equals(idUtilisateurConnecte)) {
            throw AuthException.autoDesactivationInterdite();
        }
        Utilisateur utilisateur = chargerUtilisateurExistant(idUtilisateur);
        if (!utilisateur.isActif()) {
            throw AuthException.compteDejaDesactive();
        }
        utilisateur.desactiver();

        // Base : enregistre la désactivation.
        utilisateurRepository.save(utilisateur);
    }

    // Métier : remplace le mot de passe par un mot de passe temporaire hashé.
    @Transactional
    public String reinitialiserMotDePasse(String idUtilisateur) {
        Utilisateur utilisateur = chargerUtilisateurExistant(idUtilisateur);
        String motDePasseTemporaire = genererMotDePasseTemporaire();
        utilisateur.changerMotDePasseHash(passwordEncoder.encode(motDePasseTemporaire));

        // Base : enregistre le nouveau hash.
        utilisateurRepository.save(utilisateur);
        return motDePasseTemporaire;
    }

    // Métier : centralise la recherche d'un compte ciblé par un administrateur.
    private Utilisateur chargerUtilisateurExistant(String idUtilisateur) {
        return utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(AuthException::utilisateurIntrouvable);
    }

    // Métier : génère 12 caractères sans les caractères ambigus (0, O, 1, l, I).
    private String genererMotDePasseTemporaire() {
        StringBuilder motDePasse = new StringBuilder(LONGUEUR_MOT_DE_PASSE_TEMPORAIRE);
        for (int i = 0; i < LONGUEUR_MOT_DE_PASSE_TEMPORAIRE; i++) {
            motDePasse.append(CARACTERES_MOT_DE_PASSE.charAt(aleatoire.nextInt(CARACTERES_MOT_DE_PASSE.length())));
        }
        return motDePasse.toString();
    }
}
