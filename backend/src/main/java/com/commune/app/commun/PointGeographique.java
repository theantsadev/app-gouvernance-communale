package com.commune.app.commun;

// Métier : coordonnées d'un point sur la carte (WGS 84).
public record PointGeographique(Double latitude, Double longitude) {

    // Métier : contrôle unitaire des champs.
    public void valider(String champ) {
        if (latitude == null || longitude == null) {
            throw AuthException.formulaire("Le point doit avoir une latitude et une longitude.", champ);
        }
        if (latitude < -90 || latitude > 90) {
            throw AuthException.formulaire("La latitude doit être comprise entre -90 et 90.", champ);
        }
        if (longitude < -180 || longitude > 180) {
            throw AuthException.formulaire("La longitude doit être comprise entre -180 et 180.", champ);
        }
    }
}
