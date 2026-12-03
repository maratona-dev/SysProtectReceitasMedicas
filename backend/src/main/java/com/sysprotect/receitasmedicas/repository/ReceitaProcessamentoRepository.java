package com.sysprotect.receitasmedicas.repository;

import com.sysprotect.receitasmedicas.model.ReceitaProcessamento;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceitaProcessamentoRepository extends JpaRepository<ReceitaProcessamento, UUID> {
    Optional<ReceitaProcessamento> findByReceitaId(UUID receitaId);
}
