package com.sysprotect.receitasmedicas.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sysprotect.receitasmedicas.model.Receita;

public interface ReceitaRepository
        extends JpaRepository<Receita, UUID>,
                JpaSpecificationExecutor<Receita> {

    boolean existsByCodigoReceita(String codigoReceita);

    boolean existsByHashConteudo(String hashConteudo);

    Optional<Receita> findByCodigoReceita(String codigoReceita);

    @EntityGraph(attributePaths = {"paciente", "medico", "unidadeGestora", "itens", "itens.medicamento"})
    @Query("select distinct r from Receita r where r.id = :receitaId")
    Optional<Receita> findForIaProcessamentoById(@Param("receitaId") UUID receitaId);
}