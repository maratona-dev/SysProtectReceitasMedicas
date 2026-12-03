package com.sysprotect.receitasmedicas.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.model.Fraude;
import com.sysprotect.receitasmedicas.model.Medico;
import com.sysprotect.receitasmedicas.model.Medicamento;
import com.sysprotect.receitasmedicas.model.Paciente;
import com.sysprotect.receitasmedicas.model.Receita;
import com.sysprotect.receitasmedicas.model.ReceitaItem;
import com.sysprotect.receitasmedicas.model.TipoFraude;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.datasource.url=jdbc:h2:mem:receita_repository_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver"
})
@ActiveProfiles("test")
@DisplayName("Testes do ReceitaRepository")
class ReceitaRepositoryTest {

    @Autowired
    private ReceitaRepository receitaRepository;

    @Autowired
    private ReceitaItemRepository receitaItemRepository;

    @Autowired
    private FraudeRepository fraudeRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private Paciente paciente;
    private Medico medico;
    private UnidadeGestora unidadeGestora;

    @BeforeEach
    void configurarDadosBase() {
        paciente = new Paciente(
                null,
                "Ana Silva",
                "12345678901",
                LocalDate.of(1990, 1, 1),
                true
        );
        medico = new Medico(null, "Dr. João Lima", "12345", "SP", "Clínica", true);

        entityManager.persist(paciente);
        entityManager.persist(medico);
        unidadeGestora = new UnidadeGestora();
        unidadeGestora.setCodigo("UG-TESTE");
        unidadeGestora.setNome("Unidade de teste");
        unidadeGestora.setAtivo(true);
        entityManager.persist(unidadeGestora);
        entityManager.flush();
    }

    @Test
    @DisplayName("Consulta receita pelo código e verifica unicidade de código e hash")
    void deveBuscarReceitaPorCodigoEVerificarCodigoEHashExistentes() {
        // Arrange
        Receita receita = receitaRepository.saveAndFlush(novaReceita(
                "REC-2026-001",
                "hash-conteudo-001"
        ));

        // Act
        var receitaEncontrada = receitaRepository.findByCodigoReceita("REC-2026-001");
        boolean codigoExiste = receitaRepository.existsByCodigoReceita("REC-2026-001");
        boolean hashExiste = receitaRepository.existsByHashConteudo("hash-conteudo-001");
        boolean codigoInexistente = receitaRepository.existsByCodigoReceita("inexistente");
        boolean hashInexistente = receitaRepository.existsByHashConteudo("inexistente");

        // Assert
        assertThat(receitaEncontrada).contains(receita);
        assertThat(codigoExiste).isTrue();
        assertThat(hashExiste).isTrue();
        assertThat(codigoInexistente).isFalse();
        assertThat(hashInexistente).isFalse();
    }

    @Test
    @DisplayName("Consulta itens pelo identificador da receita")
    void deveBuscarItensPeloIdDaReceita() {
        // Arrange
        Receita receita = novaReceita("REC-2026-002", "hash-conteudo-002");
        Medicamento medicamento = new Medicamento(
                null,
                "Medicamento A",
                "ANVISA-001",
                "Princípio ativo A",
                new BigDecimal("50.00"),
                "mg",
                false,
                true
        );
        entityManager.persist(medicamento);

        receita.adicionarItem(new ReceitaItem(
                null,
                null,
                medicamento,
                new BigDecimal("10.00"),
                2,
                "Um comprimido ao dia"
        ));
        receitaRepository.saveAndFlush(receita);
        entityManager.clear();

        // Act
        var itens = receitaItemRepository.findByReceitaId(receita.getId());

        // Assert
        assertThat(itens)
                .hasSize(1)
                .first()
                .satisfies(item -> {
                    assertThat(item.getReceita().getId()).isEqualTo(receita.getId());
                    assertThat(item.getMedicamento().getCodigoAnvisa()).isEqualTo("ANVISA-001");
                    assertThat(item.getQuantidade()).isEqualTo(2);
                });
    }

    @Test
    @DisplayName("Persiste fraude vinculada à receita e ao tipo")
    void devePersistirFraudeVinculadaAReceitaETipo() {
        // Arrange
        Receita receita = receitaRepository.saveAndFlush(novaReceita(
                "REC-2026-003",
                "hash-conteudo-003"
        ));
        TipoFraude tipoFraude = new TipoFraude(
                null,
                CategoriaFraude.RECEITA_VENCIDA,
                "Receita fora da validade",
                3
        );
        entityManager.persist(tipoFraude);
        Fraude fraude = new Fraude(
                null,
                receita,
                tipoFraude,
                LocalDateTime.of(2026, 1, 10, 12, 0),
                "Data de validade expirada",
                false
        );

        // Act
        fraude = fraudeRepository.saveAndFlush(fraude);
        UUID fraudeId = fraude.getId();
        entityManager.clear();

        Fraude fraudePersistida = fraudeRepository.findById(fraudeId).orElseThrow();

        // Assert
        assertThat(fraudePersistida.getReceita().getCodigoReceita()).isEqualTo("REC-2026-003");
        assertThat(fraudePersistida.getTipoFraude().getCodigo())
                .isEqualTo(CategoriaFraude.RECEITA_VENCIDA);
        assertThat(fraudePersistida.getResolvida()).isFalse();
    }

    @Test
    @DisplayName("Lista fraudes da receita em ordem de detecção")
    void deveListarFraudesDaReceitaEmOrdemDeDeteccao() {
        // Arrange
        Receita receita = receitaRepository.saveAndFlush(novaReceita("REC-FRAUDES", "hash-fraudes"));
        TipoFraude tipo = new TipoFraude(null, CategoriaFraude.RECEITA_VENCIDA, "Receita vencida", 2);
        entityManager.persist(tipo);
        Fraude maisNova = new Fraude(null, receita, tipo, LocalDateTime.of(2026, 1, 12, 10, 0), "nova", false);
        Fraude maisAntiga = new Fraude(null, receita, tipo, LocalDateTime.of(2026, 1, 10, 10, 0), "antiga", false);
        fraudeRepository.saveAllAndFlush(java.util.List.of(maisNova, maisAntiga));

        // Act
        var fraudes = fraudeRepository.findByReceitaIdOrderByDataDeteccaoAsc(receita.getId());

        // Assert
        assertThat(fraudes).hasSize(2)
                .extracting(Fraude::getDetalhesEvidencia)
                .containsExactly("antiga", "nova");
    }

    @Test
    @DisplayName("Impede duplicidade de código de receita")
    void deveImpedirCodigoDeReceitaDuplicado() {
        // Arrange
        receitaRepository.saveAndFlush(novaReceita("REC-DUPLICADA", "hash-original"));
        Receita duplicada = novaReceita("REC-DUPLICADA", "hash-diferente");

        // Act & Assert
        assertThatThrownBy(() -> receitaRepository.saveAndFlush(duplicada))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Receita novaReceita(String codigo, String hash) {
        Receita receita = new Receita(
                null,
                codigo,
                hash,
                LocalDateTime.of(2026, 1, 1, 9, 0),
                LocalDate.of(2026, 2, 1),
                null,
                false,
                true,
                paciente,
                medico
        );
        receita.setUnidadeGestora(unidadeGestora);
        return receita;
    }
}
