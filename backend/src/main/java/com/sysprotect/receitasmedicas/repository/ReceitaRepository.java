package com.sysprotect.receitasmedicas.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sysprotect.receitasmedicas.model.Receita;

public interface ReceitaRepository
        extends JpaRepository<Receita, UUID>,
                JpaSpecificationExecutor<Receita> {

    boolean existsByCodigoReceita(String codigoReceita);

    boolean existsByCodigoReceitaAndIdNot(String codigoReceita, UUID id);

    boolean existsByHashConteudo(String hashConteudo);

    boolean existsByHashConteudoAndIdNot(String hashConteudo, UUID id);

    boolean existsByPacienteId(UUID pacienteId);

    boolean existsByMedicoId(UUID medicoId);

    boolean existsByUnidadeGestoraId(UUID unidadeGestoraId);

    Optional<Receita> findByCodigoReceita(String codigoReceita);

    @EntityGraph(attributePaths = {"paciente", "medico", "unidadeGestora"})
    Optional<Receita> findComRelacionamentosById(UUID id);
}
