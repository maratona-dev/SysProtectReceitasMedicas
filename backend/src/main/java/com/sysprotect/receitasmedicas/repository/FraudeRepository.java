package com.sysprotect.receitasmedicas.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sysprotect.receitasmedicas.model.Fraude;

public interface FraudeRepository
        extends JpaRepository<Fraude, UUID>,
                JpaSpecificationExecutor<Fraude> {

    @EntityGraph(attributePaths = {"tipoFraude"})
    List<Fraude> findByReceitaId(UUID receitaId);

    @EntityGraph(attributePaths = {"receita", "tipoFraude"})
    Optional<Fraude> findComDetalhesById(UUID id);

    boolean existsByTipoFraudeId(UUID tipoFraudeId);
}
