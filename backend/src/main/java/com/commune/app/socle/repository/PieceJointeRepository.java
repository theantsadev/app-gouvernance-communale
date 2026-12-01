package com.commune.app.socle.repository;

import com.commune.app.socle.entity.PieceJointe;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PieceJointeRepository extends JpaRepository<PieceJointe, String> {

    // Base : pièces actives d'un objet, les plus récentes d'abord.
    List<PieceJointe> findByTypeObjetAndIdObjetAndActifTrueOrderByDateAjoutDesc(String typeObjet, String idObjet);

    @Query(value = "select generer_id('PIJ')", nativeQuery = true)
    String genererId();
}