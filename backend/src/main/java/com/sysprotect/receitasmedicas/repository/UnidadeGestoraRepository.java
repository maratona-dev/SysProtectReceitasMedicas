package com.sysprotect.receitasmedicas.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sysprotect.receitasmedicas.model.UnidadeGestora;

public interface UnidadeGestoraRepository
        extends JpaRepository<UnidadeGestora, UUID>,
                JpaSpecificationExecutor<UnidadeGestora> {

    Optional<UnidadeGestora> findByCodigo(String codigo);

    Optional<UnidadeGestora> findByCodigoAndAtivoTrue(String codigo);

    List<UnidadeGestora> findAllByAtivoTrue();

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, UUID id);

    boolean existsByNome(String nome);

    boolean existsByNomeAndIdNot(String nome, UUID id);

    boolean existsByIdAndAtivoTrue(UUID id);
}
