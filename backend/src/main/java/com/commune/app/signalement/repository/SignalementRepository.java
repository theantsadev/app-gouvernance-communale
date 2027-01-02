package com.commune.app.signalement.repository;

import com.commune.app.signalement.entity.Signalement;

import jakarta.persistence.LockModeType;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SignalementRepository
        extends JpaRepository<Signalement, String>, JpaSpecificationExecutor<Signalement> {

    @Query(value = "select generer_id('SIG', true, 4)", nativeQuery = true)
    String genererId();

    // Base : charge le signalement en le verrouillant jusqu'à la fin de la
    // transaction.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Signalement s where s.idSignalement = :idSignalement")
    Optional<Signalement> findPourModification(@Param("idSignalement") String idSignalement);
}
