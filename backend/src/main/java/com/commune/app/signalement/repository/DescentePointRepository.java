package com.commune.app.signalement.repository;

import com.commune.app.commun.PointGeographique;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Base : lit et écrit la colonne PostGIS de DESCENTE sans la mapper dans l'entité.
@Repository
public class DescentePointRepository {

    private final JdbcTemplate jdbcTemplate;

    public DescentePointRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Base : enregistre le point après l'insertion de la descente, dans la même transaction.
    public void enregistrer(String idDescente, PointGeographique point) {
        jdbcTemplate.update(
                "update DESCENTE set point = ST_SetSRID(ST_MakePoint(?, ?), 4326) where id_descente = ?",
                point.longitude(),
                point.latitude(),
                idDescente);
    }

    // Base : retourne le point enregistré, s'il existe.
    public Optional<PointGeographique> lire(String idDescente) {
        List<PointGeographique> points = jdbcTemplate.query(
                "select ST_Y(point) as latitude, ST_X(point) as longitude from DESCENTE"
                        + " where id_descente = ? and point is not null",
                (resultat, numero) -> new PointGeographique(
                        resultat.getDouble("latitude"),
                        resultat.getDouble("longitude")),
                idDescente);
        return points.stream().findFirst();
    }
}
