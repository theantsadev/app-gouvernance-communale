package com.commune.app.commun;

import java.util.Optional;

// Métier : formats acceptés, reconnus par le début du contenu (jamais par l'extension).
public enum TypeFichier {
    PDF("application/pdf", "pdf", new int[] { 0x25, 0x50, 0x44, 0x46, 0x2D }),
    JPEG("image/jpeg", "jpg", new int[] { 0xFF, 0xD8, 0xFF }),
    PNG("image/png", "png", new int[] { 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A });

    private final String typeMime;
    private final String extension;
    private final int[] signature;

    TypeFichier(String typeMime, String extension, int[] signature) {
        this.typeMime = typeMime;
        this.extension = extension;
        this.signature = signature;
    }

    public String typeMime() {
        return typeMime;
    }

    public String extension() {
        return extension;
    }

    public static Optional<TypeFichier> detecter(byte[] contenu) {
        for (TypeFichier type : values()) {
            if (commencePar(contenu, type.signature)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    private static boolean commencePar(byte[] contenu, int[] signature) {
        if (contenu.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((contenu[i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }
}