package com.commune.app.socle.repository;

import com.commune.app.socle.entity.Visa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface VisaRepository extends JpaRepository<Visa, String> {

    // Base : un seul visa de chaque type par objet.
    boolean existsByTypeObjetAndIdObjetAndTypeVisa(String typeObjet, String idObjet, String typeVisa);

    // Base : visas d'un objet, du plus ancien au plus récent.
    List<Visa> findByTypeObjetAndIdObjetOrderByDateVisaAsc(String typeObjet, String idObjet);

    @Query(value = "select generer_id('VIS')", nativeQuery = true)
    String genererId();
}