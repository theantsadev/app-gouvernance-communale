package com.commune.app.socle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.commune.app.socle.entity.Urgence;

public interface UrgenceRepository extends JpaRepository<Urgence, String> {

    List<Urgence> findByActifTrueOrderByNiveauAsc();
}