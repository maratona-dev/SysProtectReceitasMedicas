package com.sysprotect.receitasmedicas.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.TalaoAtivo;
import com.sysprotect.receitasmedicas.model.TalaoSuspenso;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.datasource.url=jdbc:h2:mem:talao_repository_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver"
})
@ActiveProfiles("test")
@DisplayName("Testes dos repositórios de talões")
class TalaoRepositoryTest {

    @Autowired
    private TalaoAtivoRepository talaoAtivoRepository;

    @Autowired
    private TalaoSuspensoRepository talaoSuspensoRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    @DisplayName("Deve persistir, consultar e paginar talões ativos")
    void devePersistirConsultarEPaginarTaloesAtivos() {
        // Arrange
        UnidadeGestora unidade = novaUnidadeGestora();
        AppUser usuario = novoUsuario();
        entityManager.persist(unidade);
        entityManager.persist(usuario);
        TalaoAtivo talao = new TalaoAtivo();
        talao.setUnidadeGestora(unidade);
        talao.setSerie("A");
        talao.setNumeracaoInicial(100);
        talao.setNumeracaoFinal(199);
        talao.setUsuarioCadastro(usuario);
        talao.setDataCriacao(LocalDateTime.of(2026, 1, 1, 10, 0));

        // Act
        TalaoAtivo salvo = talaoAtivoRepository.saveAndFlush(talao);
        var pagina = talaoAtivoRepository.findAll(PageRequest.of(0, 10));
        TalaoAtivo encontrado = talaoAtivoRepository.findById(salvo.getId()).orElseThrow();

        // Assert
        assertThat(pagina.getTotalElements()).isEqualTo(1);
        assertThat(encontrado.getSerie()).isEqualTo("A");
        assertThat(encontrado.getUnidadeGestora().getId()).isEqualTo(unidade.getId());
        assertThat(encontrado.getUsuarioCadastro().getId()).isEqualTo(usuario.getId());
    }

    @Test
    @DisplayName("Deve persistir, consultar e excluir talões suspensos")
    void devePersistirConsultarEExcluirTaloesSuspensos() {
        // Arrange
        UnidadeGestora unidade = novaUnidadeGestora();
        AppUser usuario = novoUsuario();
        entityManager.persist(unidade);
        entityManager.persist(usuario);
        TalaoSuspenso talao = new TalaoSuspenso();
        talao.setUnidadeGestora(unidade);
        talao.setSerie("B");
        talao.setNumeracaoInicial(200);
        talao.setNumeracaoFinal(299);
        talao.setUsuarioCadastro(usuario);
        talao.setDataCriacao(LocalDateTime.of(2026, 1, 2, 10, 0));

        // Act
        TalaoSuspenso salvo = talaoSuspensoRepository.saveAndFlush(talao);
        UUID id = salvo.getId();
        TalaoSuspenso encontrado = talaoSuspensoRepository.findById(id).orElseThrow();
        talaoSuspensoRepository.delete(encontrado);
        talaoSuspensoRepository.flush();

        // Assert
        assertThat(encontrado.getSerie()).isEqualTo("B");
        assertThat(talaoSuspensoRepository.findById(id)).isEmpty();
    }

    private UnidadeGestora novaUnidadeGestora() {
        UnidadeGestora unidade = new UnidadeGestora();
        unidade.setCodigo("UG-" + UUID.randomUUID());
        unidade.setNome("Unidade " + UUID.randomUUID());
        unidade.setAtivo(true);
        return unidade;
    }

    private AppUser novoUsuario() {
        return new AppUser("user-" + UUID.randomUUID(), "senha-hash", "Usuário de teste");
    }
}
