package com.commune.app.signalement.repository;

import com.commune.app.signalement.dto.OrdreMissionDescenteResponse;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Base : lit et verrouille les ordres de mission utilisés par une descente.
@Repository
public class OrdreMissionDescenteRepository {

    private final JdbcTemplate jdbcTemplate;

    public OrdreMissionDescenteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Base : liste uniquement les ordres visés proposés dans le formulaire.
    public List<OrdreMissionDescenteResponse> listerOrdresVises(String idStatutVise) {
        return jdbcTemplate.query(
                "select id_ordre_mission, destination from ORDRE_MISSION"
                        + " where id_statut = ? order by destination, id_ordre_mission",
                (resultat, numero) -> new OrdreMissionDescenteResponse(
                        resultat.getString("id_ordre_mission"),
                        resultat.getString("destination")),
                idStatutVise);
    }

    // Base : verrouille l'ordre jusqu'à la fin de la transaction.
    public Optional<String> trouverStatutPourModification(String idOrdreMission) {
        return jdbcTemplate.query(
                        "select id_statut from ORDRE_MISSION where id_ordre_mission = ? for update",
                        (resultat, numero) -> resultat.getString("id_statut"),
                        idOrdreMission)
                .stream()
                .findFirst();
    }
}
