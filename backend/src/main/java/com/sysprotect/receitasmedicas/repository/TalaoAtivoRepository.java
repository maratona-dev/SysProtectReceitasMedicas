package com.sysprotect.receitasmedicas.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sysprotect.receitasmedicas.model.TalaoAtivo;

public interface TalaoAtivoRepository
        extends JpaRepository<TalaoAtivo, UUID>,
                JpaSpecificationExecutor<TalaoAtivo> {
}
