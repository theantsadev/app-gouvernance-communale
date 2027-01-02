package com.commune.app.socle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.commune.app.socle.entity.TypeSignalement;

public interface TypeSignalementRepository extends JpaRepository<TypeSignalement, String> {

    // Base : types actifs d'un service, triés pour la liste déroulante.
    List<TypeSignalement> findByActifTrueAndService_IdServiceOrderByLibelleAsc(String idService);

    List<TypeSignalement> findByActifTrueOrderByLibelleAsc();
}