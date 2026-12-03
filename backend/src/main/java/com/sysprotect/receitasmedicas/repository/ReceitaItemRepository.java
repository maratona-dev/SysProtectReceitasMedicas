package com.sysprotect.receitasmedicas.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sysprotect.receitasmedicas.model.ReceitaItem;

public interface ReceitaItemRepository
        extends JpaRepository<ReceitaItem, UUID> {

    @EntityGraph(attributePaths = {"medicamento"})
    List<ReceitaItem> findByReceitaId(UUID receitaId);

    boolean existsByMedicamentoId(UUID medicamentoId);
}
