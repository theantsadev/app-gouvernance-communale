package com.commune.app.socle.repository;

import com.commune.app.socle.entity.ServiceCommunal;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceCommunalRepository extends JpaRepository<ServiceCommunal, String> {

    // Base : services actifs triés pour les listes déroulantes.
    List<ServiceCommunal> findByActifTrueOrderByNomAsc();
}