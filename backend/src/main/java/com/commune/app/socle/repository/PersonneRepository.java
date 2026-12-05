package com.commune.app.socle.repository;

import com.commune.app.socle.entity.Personne;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonneRepository extends JpaRepository<Personne, String> {

    @Query("""
            select p from Personne p
            where p.type = 'PERSONNE'
              and (
                  lower(p.nom) like lower(:motif) escape '!'
                  or lower(coalesce(p.prenom, '')) like lower(:motif) escape '!'
                  or lower(coalesce(p.telephone, '')) like lower(:motif) escape '!'
              )
            order by p.nom asc, p.prenom asc, p.idPersonne asc
            """)
    List<Personne> rechercher(@Param("motif") String motif, Pageable pageable);

    @Query(value = "select generer_id('PER')", nativeQuery = true)
    String genererId();

    // Base : demandeurs d'un signalement, triés par nom.
    @Query(value = """
            select p.* from PERSONNE p
            join SIGNALEMENT_PERSONNE sp on sp.id_personne = p.id_personne
            where sp.id_signalement = :idSignalement and sp.role = 'DEMANDEUR'
            order by p.nom, p.prenom
            """, nativeQuery = true)
    List<Personne> findDemandeursDuSignalement(@Param("idSignalement") String idSignalement);
}
