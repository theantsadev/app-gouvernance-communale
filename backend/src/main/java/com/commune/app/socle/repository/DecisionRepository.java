package com.commune.app.socle.repository;

import com.commune.app.socle.entity.Decision;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DecisionRepository extends JpaRepository<Decision, String> {

    // Base : une seule décision de chaque type par objet.
    boolean existsByTypeObjetAndIdObjetAndTypeDecision(String typeObjet, String idObjet, String typeDecision);

    // Base : décisions d'un objet, de la plus ancienne à la plus récente.
    List<Decision> findByTypeObjetAndIdObjetOrderByDateDecisionAsc(String typeObjet, String idObjet);

    @Query(value = "select generer_id('DEC')", nativeQuery = true)
    String genererId();
}
