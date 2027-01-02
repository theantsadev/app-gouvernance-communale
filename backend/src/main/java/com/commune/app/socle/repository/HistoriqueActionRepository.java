package com.commune.app.socle.repository;

import com.commune.app.socle.entity.HistoriqueAction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface HistoriqueActionRepository extends JpaRepository<HistoriqueAction, String> {

    @Query(value = "select generer_id('HAC')", nativeQuery = true)
    String genererId();

    List<HistoriqueAction> findByTypeObjetAndIdObjetOrderByDateActionAscIdActionAsc(
            String typeObjet,
            String idObjet);
}
