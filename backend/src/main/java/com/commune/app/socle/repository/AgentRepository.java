package com.commune.app.socle.repository;

import com.commune.app.socle.dto.AgentResponse;
import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Agent;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Query("""
            select a from Agent a
              WHERE
                  lower(a.nom) like lower(:motif) escape '!'
                  or lower(coalesce(a.prenom, '')) like lower(:motif) escape '!'
                  or lower(coalesce(a.telephone, '')) like lower(:motif) escape '!'

            order by a.nom asc, a.prenom asc, a.idAgent asc
            """)
    List<Agent> rechercher(@Param("motif") String motif, Pageable pageable);
}