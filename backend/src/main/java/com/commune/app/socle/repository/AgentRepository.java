package com.commune.app.socle.repository;

import com.commune.app.socle.entity.Agent;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AgentRepository extends JpaRepository<Agent, String> {

    // Base : liste triée, avec le service et le FKT chargés en une seule requête.
    @EntityGraph(attributePaths = { "service", "fkt" })
    List<Agent> findAllByOrderByNomAscPrenomAsc();

    @EntityGraph(attributePaths = { "service", "fkt" })
    Optional<Agent> findById(String idAgent); // idem findAllByOrderByNomAscPrenomAsc

    boolean existsByMatriculeIgnoreCase(String matricule);

    boolean existsByMatriculeIgnoreCaseAndIdAgentNot(String matricule, String idAgent);

    @Query(value = "select generer_id('AGE')", nativeQuery = true)
    String genererId();
}