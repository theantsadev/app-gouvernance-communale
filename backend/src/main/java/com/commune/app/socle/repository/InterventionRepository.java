package com.commune.app.socle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.commune.app.socle.entity.Intervention;

/**
 * InterventionRepository
 */
public interface InterventionRepository extends JpaRepository<Intervention, String> {
    @Query(value = "select generer_id('INT')", nativeQuery = true)
    String genererId();

}
