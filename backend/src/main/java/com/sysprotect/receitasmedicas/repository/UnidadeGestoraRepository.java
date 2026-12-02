package com.sysprotect.receitasmedicas.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sysprotect.receitasmedicas.model.UnidadeGestora;

public interface UnidadeGestoraRepository extends JpaRepository<UnidadeGestora, UUID> {

    Optional<UnidadeGestora> findByCodigo(String codigo);

    Optional<UnidadeGestora> findByCodigoAndAtivoTrue(String codigo);

    List<UnidadeGestora> findAllByAtivoTrue();

    boolean existsByCodigo(String codigo);

    boolean existsByNome(String nome);

    boolean existsByIdAndAtivoTrue(UUID id);
}