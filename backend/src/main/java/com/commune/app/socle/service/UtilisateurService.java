package com.commune.app.socle.service;

import com.commune.app.commun.AuthException;
import com.commune.app.socle.dto.InfoPersonnelle;
import com.commune.app.socle.dto.LoginRequest;
import com.commune.app.socle.dto.UtilisateurRequest;
import com.commune.app.socle.dto.UtilisateurResponse;
import com.commune.app.socle.entity.Role;
import com.commune.app.socle.entity.Utilisateur;
import com.commune.app.socle.repository.UtilisateurRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;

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
}
