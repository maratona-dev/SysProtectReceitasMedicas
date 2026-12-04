package com.sysprotect.receitasmedicas.repository;

import com.sysprotect.receitasmedicas.model.IaProcessamento;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IaProcessamentoRepository extends JpaRepository<IaProcessamento, UUID> {
    Optional<IaProcessamento> findFirstByReceita_IdOrderByCriadoEmDesc(UUID receitaId);
}
