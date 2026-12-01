package com.commune.app.signalement.repository;

import com.commune.app.signalement.entity.SignalementPersonne;
import com.commune.app.signalement.entity.SignalementPersonneId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SignalementPersonneRepository
        extends JpaRepository<SignalementPersonne, SignalementPersonneId> {
}
