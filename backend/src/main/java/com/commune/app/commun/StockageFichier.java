package com.commune.app.commun;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

// Métier : lit et écrit les fichiers sur le disque, sous un dossier racine unique.
@Component
public class StockageFichier {

    private final Path racine;

    public StockageFichier(@Value("${app.stockage.dossier}") String dossier) {
        this.racine = Path.of(dossier).toAbsolutePath().normalize();
    }

    // Métier : écrit le fichier et retourne son chemin relatif à la racine.
    public String enregistrer(byte[] contenu, String sousDossier, String nomStocke) {
        String chemin = sousDossier + "/" + nomStocke;
        Path cible = resoudre(chemin);
        try {
            Files.createDirectories(cible.getParent());
            Files.write(cible, contenu, StandardOpenOption.CREATE_NEW);
        } catch (IOException exception) {
            throw new IllegalStateException("Écriture du fichier impossible.", exception);
        }
        return chemin;
    }

    public Resource lire(String chemin) {
        Path fichier = resoudre(chemin);
        if (!Files.isReadable(fichier)) {
            throw new IllegalStateException("Fichier absent du stockage : " + chemin);
        }
        return new FileSystemResource(fichier);
    }

    // Métier : nettoyage après un échec d'enregistrement en base.
    public void supprimerSilencieusement(String chemin) {
        try {
            Files.deleteIfExists(resoudre(chemin));
        } catch (IOException | RuntimeException exception) {
            // le fichier orphelin reste sur le disque, sans conséquence pour les données
        }
    }

    // Métier : refuse tout chemin qui sortirait du dossier racine.
    private Path resoudre(String chemin) {
        Path cible = racine.resolve(chemin).normalize();
        if (!cible.startsWith(racine)) {
            throw new IllegalStateException("Chemin de stockage invalide.");
        }
        return cible;
    }
}