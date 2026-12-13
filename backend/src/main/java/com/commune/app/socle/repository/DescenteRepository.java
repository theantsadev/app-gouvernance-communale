package com.commune.app.socle.repository;

import com.commune.app.socle.entity.Descente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DescenteRepository extends JpaRepository<Descente, String> {

    // Base : liste les descentes d'un ordre de mission, triées par identifiant.
    List<Descente> findByIdOrdreMissionOrderByIdDescenteAsc(String idOrdreMission);

    // Base : génère l'identifiant de descente.
    @Query(value = "select generer_id('DSC')", nativeQuery = true)
    String genererId();
}
