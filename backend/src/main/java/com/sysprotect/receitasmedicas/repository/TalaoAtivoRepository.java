package com.sysprotect.receitasmedicas.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sysprotect.receitasmedicas.model.TalaoAtivo;

public interface TalaoAtivoRepository
        extends JpaRepository<TalaoAtivo, UUID>,
                JpaSpecificationExecutor<TalaoAtivo> {

    @EntityGraph(attributePaths = {"unidadeGestora", "usuarioCadastro", "usuarioAlteracao"})
    Optional<TalaoAtivo> findComDetalhesById(UUID id);

    @Query("""
            SELECT COUNT(t) > 0 FROM TalaoAtivo t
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
            SELECT COUNT(t) > 0 FROM TalaoAtivo t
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
            SELECT COUNT(t) > 0 FROM TalaoAtivo t
            WHERE t.unidadeGestora.id = :unidadeGestoraId
              AND UPPER(t.serie) = UPPER(:serie)
              AND :numero BETWEEN t.numeracaoInicial AND t.numeracaoFinal
            """)
    boolean existsNumeroEmFaixaAtiva(
            @Param("unidadeGestoraId") UUID unidadeGestoraId,
            @Param("serie") String serie,
            @Param("numero") Integer numero);

    boolean existsByUnidadeGestoraId(UUID unidadeGestoraId);
}
