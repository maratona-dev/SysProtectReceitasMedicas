package com.sysprotect.receitasmedicas.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sysprotect.receitasmedicas.model.TalaoSuspenso;

public interface TalaoSuspensoRepository
        extends JpaRepository<TalaoSuspenso, UUID>,
                JpaSpecificationExecutor<TalaoSuspenso> {
}
