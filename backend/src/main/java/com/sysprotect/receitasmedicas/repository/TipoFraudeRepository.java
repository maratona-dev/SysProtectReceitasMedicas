package com.sysprotect.receitasmedicas.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.model.TipoFraude;

public interface TipoFraudeRepository
        extends JpaRepository<TipoFraude, UUID>,
                JpaSpecificationExecutor<TipoFraude> {

    boolean existsByCodigo(CategoriaFraude codigo);

    boolean existsByCodigoAndIdNot(CategoriaFraude codigo, UUID id);

    Optional<TipoFraude> findByCodigo(CategoriaFraude codigo);
}
