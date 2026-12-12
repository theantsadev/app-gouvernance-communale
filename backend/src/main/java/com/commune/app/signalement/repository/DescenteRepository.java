package com.commune.app.signalement.repository;

import com.commune.app.signalement.entity.Descente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DescenteRepository extends JpaRepository<Descente, String> {

    @Query(value = "select generer_id('DSC')", nativeQuery = true)
    String genererId();
}
