package com.commune.app.socle.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.commune.app.socle.entity.OrdreMission;

public interface OrdreMissionRepository extends JpaRepository<OrdreMission, String> {

    // Base : dernier ordre de mission d'une intervention.
    Optional<OrdreMission> findFirstByIdInterventionOrderByIdOrdreMissionDesc(String idIntervention);

    // Base : ordres de mission d'une intervention, du plus ancien au plus récent.
    List<OrdreMission> findByIdInterventionOrderByIdOrdreMissionAsc(String idIntervention);

    // Base : verrouille l'ordre de mission jusqu'à la fin de la transaction.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OrdreMission o where o.idOrdreMission = :idOrdreMission")
    Optional<OrdreMission> findPourModification(@Param("idOrdreMission") String idOrdreMission);

    // Base : numéro ORM-AAAA-NNNN, le compteur repart chaque année.
    @Query(value = "select generer_id('ORM', true, 4)", nativeQuery = true)
    String genererId();
}
