package com.commune.app.signalement.repository;

import com.commune.app.signalement.entity.Devis;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DevisRepository extends JpaRepository<Devis, String> {

    // Base : dernière version du devis d'un signalement.
    Optional<Devis> findFirstByIdSignalementOrderByVersionDesc(String idSignalement);

    // Base : verrouille le devis jusqu'à la fin de la transaction.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Devis d where d.idDevis = :idDevis")
    Optional<Devis> findPourModification(@Param("idDevis") String idDevis);

    // Base : toutes les versions d'un signalement, de la plus ancienne à la plus
    // récente.
    List<Devis> findByIdSignalementOrderByVersionAsc(String idSignalement);

    @Query(value = "select generer_id('DEV')", nativeQuery = true)
    String genererId();

    @Query(value = "select generer_id('DVL')", nativeQuery = true)
    String genererIdLigne();
}