package com.commune.app.socle.repository;

import com.commune.app.socle.entity.Fkt;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FktRepository extends JpaRepository<Fkt, String> {

    // Base : FKT actifs triés pour les listes déroulantes.
    List<Fkt> findByActifTrueOrderByNomAsc();
}