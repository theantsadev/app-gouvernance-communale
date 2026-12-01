package com.commune.app.socle.repository;

import com.commune.app.commun.TypeObjet;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Base : vérifie qu'un objet existe, sans entité (les tables sont celles de l'énumération TypeObjet).
@Repository
public class ObjetExistenceRepository {

    private final JdbcTemplate jdbcTemplate;

    public ObjetExistenceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existe(TypeObjet type, String idObjet) {
        // La table et la colonne viennent de l'énumération, jamais de la saisie.
        String sql = "select exists(select 1 from " + type.table() + " where " + type.colonneId() + " = ?)";
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, idObjet));
    }
}