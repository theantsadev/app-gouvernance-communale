package com.commune.app.socle.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.commune.app.socle.entity.Statut;
import java.util.List;

/**
 * StatutRepository
 */

public interface StatutRepository extends JpaRepository<Statut, String> {

    List<Statut> findByTypeObjetAndActifTrueOrderByCodeAsc(String typeObjet);
}