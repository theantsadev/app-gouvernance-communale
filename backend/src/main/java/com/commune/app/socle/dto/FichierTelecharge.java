package com.commune.app.socle.dto;

import org.springframework.core.io.Resource;

// Métier : fichier prêt à être téléchargé, avec le nom à proposer à l'utilisateur.
public record FichierTelecharge(Resource contenu, String nomOriginal, String typeMime) {
}