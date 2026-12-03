package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import com.sysprotect.receitasmedicas.dto.request.TalaoSuspensoRequestDto;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.TalaoSuspenso;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.TalaoSuspensoRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do TalaoSuspensoServiceImpl")
class TalaoSuspensoServiceImplTest {
    @Mock TalaoSuspensoRepository repository;
    @Mock UnidadeGestoraRepository unidadeRepository;
    @Mock AppUserRepository userRepository;
    @InjectMocks TalaoSuspensoServiceImpl service;

    @AfterEach
    void limparAutenticacao() { SecurityContextHolder.clearContext(); }

    @Test @DisplayName("Rejeita faixa de numeração invertida")
    void createRejeitaFaixaInvalida() {
        // Arrange
        TalaoSuspensoRequestDto request = new TalaoSuspensoRequestDto(UUID.randomUUID(), "A", 20, 10, null);
        // Act & Assert
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test @DisplayName("Retorna erro ao buscar talão inexistente")
    void findByIdNaoEncontrado() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        // Act & Assert
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException.class);
    }

    @Test @DisplayName("Lista talões suspensos com unidade e série")
    void findAllComFiltros() {
        // Arrange
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());
        // Act
        Page<?> result = service.findAll(Pageable.unpaged(), UUID.randomUUID(), "A");
        // Assert
        assertThat(result).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test @DisplayName("Cria talão suspenso e registra o usuário de cadastro")
    void createSucesso() {
        // Arrange
        autenticar("ana");
        UUID unidadeId = UUID.randomUUID();
        when(unidadeRepository.findById(unidadeId)).thenReturn(Optional.of(unidade(unidadeId)));
        when(userRepository.findByUsername("ana")).thenReturn(Optional.of(new AppUser("ana", "hash", "Ana")));
        when(repository.save(any(TalaoSuspenso.class))).thenAnswer(invocation -> invocation.getArgument(0));
        // Act
        var result = service.create(new TalaoSuspensoRequestDto(unidadeId, " A ", 1, 10, "teste"));
        // Assert
        assertThat(result.serie()).isEqualTo("A");
        assertThat(result.usuarioCadastro().username()).isEqualTo("ana");
        assertThat(result.dataCriacao()).isNotNull();
    }

    @Test @DisplayName("Atualiza talão suspenso e registra usuário e data de alteração")
    void updateSucesso() {
        // Arrange
        autenticar("ana");
        UUID id = UUID.randomUUID(), unidadeId = UUID.randomUUID();
        TalaoSuspenso atual = new TalaoSuspenso();
        atual.setUnidadeGestora(unidade(unidadeId));
        atual.setUsuarioCadastro(new AppUser("autor", "hash", "Autor"));
        when(repository.findById(id)).thenReturn(Optional.of(atual));
        when(unidadeRepository.findById(unidadeId)).thenReturn(Optional.of(unidade(unidadeId)));
        when(userRepository.findByUsername("ana")).thenReturn(Optional.of(new AppUser("ana", "hash", "Ana")));
        when(repository.save(atual)).thenReturn(atual);
        // Act
        var result = service.update(id, new TalaoSuspensoRequestDto(unidadeId, "B", 2, 20, null));
        // Assert
        assertThat(result.serie()).isEqualTo("B");
        assertThat(result.usuarioAlteracao().username()).isEqualTo("ana");
        assertThat(result.dataAlteracao()).isNotNull();
    }

    @Test @DisplayName("Exclui talão suspenso existente")
    void deleteSucesso() {
        // Arrange
        UUID id = UUID.randomUUID();
        TalaoSuspenso model = new TalaoSuspenso();
        when(repository.findById(id)).thenReturn(Optional.of(model));
        // Act
        service.delete(id);
        // Assert
        verify(repository).delete(model);
    }

    private void autenticar(String username) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "", List.of()));
    }

    private UnidadeGestora unidade(UUID id) {
        UnidadeGestora unidade = new UnidadeGestora();
        unidade.setId(id); unidade.setCodigo("UG"); unidade.setNome("Unidade"); unidade.setAtivo(true);
        return unidade;
    }

    @Test
    @DisplayName("findAll ignora unidade e serie ausentes ou em branco")
    void findAllSemFiltrosOuSerieEmBranco() {
        // Arrange
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());

        // Act
        Page<?> semFiltros = service.findAll(Pageable.unpaged(), null, null);
        Page<?> serieEmBranco = service.findAll(Pageable.unpaged(), null, "   ");

        // Assert
        assertThat(semFiltros).isEmpty();
        assertThat(serieEmBranco).isEmpty();
        verify(repository, times(2)).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("Recusa cadastro sem autenticacao e com usuario anonimo")
    void createSemAutenticacaoOuComUsuarioAnonimo() {
        // Arrange
        UUID unidadeId = UUID.randomUUID();
        when(unidadeRepository.findById(unidadeId)).thenReturn(Optional.of(unidade(unidadeId)));
        var request = new TalaoSuspensoRequestDto(unidadeId, "A", 1, 10, null);

        // Act & Assert
        SecurityContextHolder.clearContext();
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(RegraDeNegocioException.class);

        var autenticacaoSemNome = mock(org.springframework.security.core.Authentication.class);
        SecurityContextHolder.getContext().setAuthentication(autenticacaoSemNome);
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(RegraDeNegocioException.class);

        autenticar("anonymousUser");
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(RegraDeNegocioException.class);
        verifyNoInteractions(userRepository, repository);
    }

    @Test
    @DisplayName("Retorna erro quando usuario autenticado nao existe")
    void createUsuarioAutenticadoNaoEncontrado() {
        // Arrange
        autenticar("usuario-ausente");
        UUID unidadeId = UUID.randomUUID();
        when(unidadeRepository.findById(unidadeId)).thenReturn(Optional.of(unidade(unidadeId)));
        when(userRepository.findByUsername("usuario-ausente")).thenReturn(Optional.empty());
        var request = new TalaoSuspensoRequestDto(unidadeId, "A", 1, 10, null);

        // Act & Assert
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException.class);
        verify(repository, never()).save(any(TalaoSuspenso.class));
    }

    @Test
    @DisplayName("Aceita faixa incompleta na camada de servico sem comparar numeros ausentes")
    void createFaixaComNumeracaoNula() {
        // Arrange
        autenticar("ana");
        UUID unidadeId = UUID.randomUUID();
        when(unidadeRepository.findById(unidadeId)).thenReturn(Optional.of(unidade(unidadeId)));
        when(userRepository.findByUsername("ana")).thenReturn(Optional.of(new AppUser("ana", "hash", "Ana")));
        when(repository.save(any(TalaoSuspenso.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        var inicialAusente = service.create(new TalaoSuspensoRequestDto(unidadeId, "A", null, 10, null));
        var finalAusente = service.create(new TalaoSuspensoRequestDto(unidadeId, "B", 1, null, null));

        // Assert
        assertThat(inicialAusente).isNotNull();
        assertThat(finalAusente).isNotNull();
        verify(repository, times(2)).save(any(TalaoSuspenso.class));
    }

}
