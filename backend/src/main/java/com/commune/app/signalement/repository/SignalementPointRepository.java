package com.commune.app.signalement.repository;

import com.commune.app.commun.PointGeographique;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Base : lit et écrit la colonne point (PostGIS) de SIGNALEMENT, sans la mapper dans l'entité.
@Repository
public class SignalementPointRepository {

    private final JdbcTemplate jdbcTemplate;

    public SignalementPointRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Base : à appeler dans la même transaction, une fois le signalement inséré (saveAndFlush).
    public void enregistrer(String idSignalement, PointGeographique point) {
        jdbcTemplate.update(
                "update SIGNALEMENT set point = ST_SetSRID(ST_MakePoint(?, ?), 4326) where id_signalement = ?",
                point.longitude(),
                point.latitude(),
                idSignalement);
    }

    public Optional<PointGeographique> lire(String idSignalement) {
        List<PointGeographique> points = jdbcTemplate.query(
                "select ST_Y(point) as latitude, ST_X(point) as longitude from SIGNALEMENT"
                        + " where id_signalement = ? and point is not null",
                (resultat, numero) -> new PointGeographique(
                        resultat.getDouble("latitude"),
                        resultat.getDouble("longitude")),
                idSignalement);
        return points.stream().findFirst();
    }
}
