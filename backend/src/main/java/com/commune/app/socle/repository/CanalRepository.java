package com.commune.app.socle.repository;

import com.commune.app.socle.entity.Canal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CanalRepository extends JpaRepository<Canal, String> {

    List<Canal> findByActifTrueOrderByLibelleAsc();
}
