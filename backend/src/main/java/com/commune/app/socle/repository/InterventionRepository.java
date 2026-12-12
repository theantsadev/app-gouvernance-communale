package com.commune.app.socle.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.commune.app.socle.entity.Intervention;

/**
 * InterventionRepository
 */
public interface InterventionRepository extends JpaRepository<Intervention, String> {
    @Query(value = "select generer_id('INT')", nativeQuery = true)
    String genererId();

    List<Intervention> findByTypeObjetAndIdObjetOrderByDatePrevueAsc(String typeObjet, String idObjet);

    // Base : verrouille l'intervention jusqu'à la fin de la transaction.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Intervention i where i.idIntervention = :idIntervention")
    Optional<Intervention> findPourModification(@Param("idIntervention") String idIntervention);

}
