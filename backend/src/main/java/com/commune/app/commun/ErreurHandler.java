package com.commune.app.commun;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ErreurHandler {

    // Intégration : transforme les erreurs métier dans le format de l'API.
    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ErreurResponse> gererAuthException(AuthException exception) {
        int statut = switch (exception.getCode()) {
            case "FORMULAIRE_INVALIDE" -> 400;
            case "AUTH_COMPTE_DESACTIVE", "AUTO_DESACTIVATION_INTERDITE" -> 403;
            case "UTILISATEUR_INTROUVABLE", "AGENT_INTROUVABLE",
                    "PIECE_JOINTE_INTROUVABLE", "OBJET_INTROUVABLE" ->
                404;
            case "COMPTE_DEJA_DESACTIVE", "AGENT_DEJA_DESACTIVE" -> 409;
            default -> 401;
        };
        return ResponseEntity.status(statut)
                .body(new ErreurResponse(
                        exception.getCode(),
                        exception.getMessage(),
                        exception.getChamp()));
    }
}
