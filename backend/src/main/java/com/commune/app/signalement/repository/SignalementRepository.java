package com.commune.app.signalement.repository;

import com.commune.app.signalement.entity.Signalement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SignalementRepository extends JpaRepository<Signalement, String> {

    @Query(value = "select generer_id('SIG', true, 4)", nativeQuery = true)
    String genererId();
}
