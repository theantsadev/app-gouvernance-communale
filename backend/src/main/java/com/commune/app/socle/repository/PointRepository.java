package com.commune.app.socle.repository;

import com.commune.app.commun.PointGeographique;
import com.commune.app.commun.TypeObjet;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Base : lit et écrit les points PostGIS des objets déclarés dans TypeObjet.
@Repository
public class PointRepository {

    private final JdbcTemplate jdbcTemplate;

    public PointRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Base : enregistre le point dans la même transaction que l'objet.
    public void enregistrer(TypeObjet typeObjet, String idObjet, PointGeographique point) {
        jdbcTemplate.update(
                "update " + typeObjet.table() + " set point = ST_SetSRID(ST_MakePoint(?, ?), 4326)"
                        + " where " + typeObjet.colonneId() + " = ?",
                point.longitude(),
                point.latitude(),
                idObjet);
    }

    // Base : retourne le point de l'objet, s'il existe.
    public Optional<PointGeographique> lire(TypeObjet typeObjet, String idObjet) {
        List<PointGeographique> points = jdbcTemplate.query(
                "select ST_Y(point) as latitude, ST_X(point) as longitude from " + typeObjet.table()
                        + " where " + typeObjet.colonneId() + " = ? and point is not null",
                (resultat, numero) -> new PointGeographique(
                        resultat.getDouble("latitude"),
                        resultat.getDouble("longitude")),
                idObjet);
        return points.stream().findFirst();
    }
}
