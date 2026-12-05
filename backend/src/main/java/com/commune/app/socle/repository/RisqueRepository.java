package com.commune.app.socle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.commune.app.socle.entity.Risque;

public interface RisqueRepository extends JpaRepository<Risque, String> {

    List<Risque> findByActifTrueOrderByLibelleAsc();
}