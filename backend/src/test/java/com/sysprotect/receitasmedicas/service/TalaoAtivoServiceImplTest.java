package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
import com.sysprotect.receitasmedicas.dto.request.TalaoAtivoRequestDto;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.TalaoAtivo;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.TalaoAtivoRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do TalaoAtivoServiceImpl")
class TalaoAtivoServiceImplTest {
    @Mock TalaoAtivoRepository repository;
    @Mock UnidadeGestoraRepository unidadeRepository;
    @Mock AppUserRepository userRepository;
    @InjectMocks TalaoAtivoServiceImpl service;

    @AfterEach
    void limparAutenticacao() { SecurityContextHolder.clearContext(); }

    @Test @DisplayName("Rejeita faixa de numeração invertida")
    void createRejeitaFaixaInvalida() {
        // Arrange
        TalaoAtivoRequestDto request = new TalaoAtivoRequestDto(UUID.randomUUID(), "A", 20, 10, null);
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

    @Test @DisplayName("Lista talões ativos com unidade e série")
    void findAllComFiltros() {
        // Arrange
        doReturn(Page.empty()).when(repository).findBy(any(PredicateSpecification.class), any());
        // Act
        Page<?> result = service.findAll(Pageable.unpaged(), UUID.randomUUID(), "A");
        // Assert
        assertThat(result).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test @DisplayName("Cria talão ativo e registra o usuário de cadastro")
    void createSucesso() {
        // Arrange
        autenticar("ana");
        UUID unidadeId = UUID.randomUUID();
        UnidadeGestora unidade = unidade(unidadeId);
        AppUser usuario = new AppUser("ana", "hash", "Ana");
        when(unidadeRepository.findById(unidadeId)).thenReturn(Optional.of(unidade));
        when(userRepository.findByUsername("ana")).thenReturn(Optional.of(usuario));
        when(repository.save(any(TalaoAtivo.class))).thenAnswer(invocation -> invocation.getArgument(0));
        // Act
        var result = service.create(new TalaoAtivoRequestDto(unidadeId, " A ", 1, 10, "teste"));
        // Assert
        assertThat(result.serie()).isEqualTo("A");
        assertThat(result.usuarioCadastro().username()).isEqualTo("ana");
        assertThat(result.dataCriacao()).isNotNull();
    }

    @Test @DisplayName("Atualiza talão ativo e registra usuário e data de alteração")
    void updateSucesso() {
        // Arrange
        autenticar("ana");
        UUID id = UUID.randomUUID(), unidadeId = UUID.randomUUID();
        TalaoAtivo atual = new TalaoAtivo();
        atual.setUnidadeGestora(unidade(unidadeId));
        atual.setUsuarioCadastro(new AppUser("autor", "hash", "Autor"));
        when(repository.findById(id)).thenReturn(Optional.of(atual));
        when(unidadeRepository.findById(unidadeId)).thenReturn(Optional.of(unidade(unidadeId)));
        when(userRepository.findByUsername("ana")).thenReturn(Optional.of(new AppUser("ana", "hash", "Ana")));
        when(repository.save(atual)).thenReturn(atual);
        // Act
        var result = service.update(id, new TalaoAtivoRequestDto(unidadeId, "B", 2, 20, null));
        // Assert
        assertThat(result.serie()).isEqualTo("B");
        assertThat(result.usuarioAlteracao().username()).isEqualTo("ana");
        assertThat(result.dataAlteracao()).isNotNull();
    }

    @Test @DisplayName("Exclui talão ativo existente")
    void deleteSucesso() {
        // Arrange
        UUID id = UUID.randomUUID();
        TalaoAtivo model = new TalaoAtivo();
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
}
