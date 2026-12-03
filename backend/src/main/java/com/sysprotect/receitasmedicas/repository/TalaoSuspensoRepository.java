package com.sysprotect.receitasmedicas.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sysprotect.receitasmedicas.model.TalaoSuspenso;

public interface TalaoSuspensoRepository
        extends JpaRepository<TalaoSuspenso, UUID>,
                JpaSpecificationExecutor<TalaoSuspenso> {

    @EntityGraph(attributePaths = {"unidadeGestora", "usuarioCadastro", "usuarioAlteracao"})
    Optional<TalaoSuspenso> findComDetalhesById(UUID id);

    @Query("""
            SELECT COUNT(t) > 0 FROM TalaoSuspenso t
            WHERE t.unidadeGestora.id = :unidadeGestoraId
              AND UPPER(t.serie) = UPPER(:serie)
              AND t.numeracaoInicial <= :numeracaoFinal
              AND t.numeracaoFinal >= :numeracaoInicial
            """)
    boolean existsFaixaSobreposta(
            @Param("unidadeGestoraId") UUID unidadeGestoraId,
            @Param("serie") String serie,
            @Param("numeracaoInicial") Integer numeracaoInicial,
            @Param("numeracaoFinal") Integer numeracaoFinal);

    @Query("""
            SELECT COUNT(t) > 0 FROM TalaoSuspenso t
            WHERE t.unidadeGestora.id = :unidadeGestoraId
              AND UPPER(t.serie) = UPPER(:serie)
              AND t.numeracaoInicial <= :numeracaoFinal
              AND t.numeracaoFinal >= :numeracaoInicial
              AND t.id <> :id
            """)
    boolean existsFaixaSobrepostaExcluindoId(
            @Param("unidadeGestoraId") UUID unidadeGestoraId,
            @Param("serie") String serie,
            @Param("numeracaoInicial") Integer numeracaoInicial,
            @Param("numeracaoFinal") Integer numeracaoFinal,
            @Param("id") UUID id);

    @Query("""
            SELECT COUNT(t) > 0 FROM TalaoSuspenso t
            WHERE t.unidadeGestora.id = :unidadeGestoraId
              AND UPPER(t.serie) = UPPER(:serie)
              AND :numero BETWEEN t.numeracaoInicial AND t.numeracaoFinal
            """)
    boolean existsNumeroEmFaixaSuspensa(
            @Param("unidadeGestoraId") UUID unidadeGestoraId,
            @Param("serie") String serie,
            @Param("numero") Integer numero);

    boolean existsByUnidadeGestoraId(UUID unidadeGestoraId);
}
