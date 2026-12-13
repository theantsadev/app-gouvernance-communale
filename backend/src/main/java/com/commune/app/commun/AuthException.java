package com.commune.app.commun;

// Métier : transporte le code et le champ d'une erreur d'authentification.
public class AuthException extends RuntimeException {

    private final String code;
    private final String champ;

    public AuthException(String code, String message) {
        this(code, message, null);
    }

    public AuthException(String code, String message, String champ) {
        super(message);
        this.code = code;
        this.champ = champ;
    }

    public static AuthException formulaire(String message, String champ) {
        return new AuthException("FORMULAIRE_INVALIDE", message, champ);
    }

    public static AuthException identifiantsInvalides() {
        return new AuthException(
                "AUTH_IDENTIFIANTS_INVALIDES",
                "E-mail ou mot de passe incorrect.");
    }

    public static AuthException utilisateurIntrouvable() {
        return new AuthException(
                "UTILISATEUR_INTROUVABLE",
                "Utilisateur introuvable.");
    }

    public static AuthException compteDejaDesactive() {
        return new AuthException(
                "COMPTE_DEJA_DESACTIVE",
                "Ce compte est déjà désactivé.");
    }

    public static AuthException autoDesactivationInterdite() {
        return new AuthException(
                "AUTO_DESACTIVATION_INTERDITE",
                "Vous ne pouvez pas désactiver votre propre compte.");
    }

    public static AuthException agentIntrouvable() {
        return new AuthException(
                "AGENT_INTROUVABLE",
                "Agent introuvable.");
    }

    public static AuthException agentDejaDesactive() {
        return new AuthException(
                "AGENT_DEJA_DESACTIVE",
                "Cet agent est déjà désactivé.");
    }

    public static AuthException pieceJointeIntrouvable() {
        return new AuthException(
                "PIECE_JOINTE_INTROUVABLE",
                "Pièce jointe introuvable.");
    }

    public static AuthException objetIntrouvable() {
        return new AuthException(
                "OBJET_INTROUVABLE",
                "L'objet auquel joindre le fichier est introuvable.");
    }

    public static AuthException canalIntrouvable() {
        return new AuthException(
                "CANAL_INTROUVABLE",
                "Canal de réception introuvable ou désactivé.");
    }

    public static AuthException personneIntrouvable() {
        return new AuthException(
                "PERSONNE_INTROUVABLE",
                "Demandeur introuvable.");
    }

    public static AuthException permissionRefusee() {
        return new AuthException(
                "PERMISSION_REFUSEE",
                "Vous n'avez pas la permission d'effectuer cette action.");
    }

    public static AuthException visaDejaEnregistre() {
        return new AuthException(
                "VISA_DEJA_ENREGISTRE",
                "Ce visa a déjà été enregistré.");
    }

    public static AuthException decisionDejaEnregistree() {
        return new AuthException(
                "DECISION_DEJA_ENREGISTREE",
                "Cette décision a déjà été enregistrée.");
    }

    public static AuthException signalementIntrouvable() {
        return new AuthException(
                "SIGNALEMENT_INTROUVABLE",
                "Signalement introuvable.");
    }

    public static AuthException interventionIntrouvable() {
        return new AuthException(
                "INTERVENTION_INTROUVABLE",
                "Intervention introuvable.");
    }

    public static AuthException descenteIntrouvable() {
        return new AuthException(
                "DESCENTE_INTROUVABLE",
                "Descente introuvable.");
    }

    public static AuthException ordreMissionIntrouvable() {
        return new AuthException(
                "ORDRE_MISSION_INTROUVABLE",
                "Ordre de mission introuvable.");
    }

    public static AuthException objetVerrouille(String libelleStatut) {
        return new AuthException(
                "OBJET_VERROUILLE",
                "Cet objet ne peut plus être modifié : son statut est « " + libelleStatut + " ».");
    }

    public static AuthException statutIncompatible(String message) {
        return new AuthException("STATUT_INCOMPATIBLE", message);
    }

    public static AuthException devisIntrouvable() {
        return new AuthException("DEVIS_INTROUVABLE", "Devis introuvable.");
    }

    public String getCode() {
        return code;
    }

    public String getChamp() {
        return champ;
    }
}
