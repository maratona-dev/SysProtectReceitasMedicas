package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import org.springframework.context.ApplicationEventPublisher;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import com.sysprotect.receitasmedicas.dto.request.ReceitaItemRequestDto;
import com.sysprotect.receitasmedicas.dto.request.ReceitaRequestDto;
import com.sysprotect.receitasmedicas.dto.response.ReceitaResponseDto;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.ReceitaItemMapper;
import com.sysprotect.receitasmedicas.mapper.ReceitaMapper;
import com.sysprotect.receitasmedicas.model.*;
import com.sysprotect.receitasmedicas.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ReceitaServiceImpl")
class ReceitaServiceImplTest {
    @Mock ReceitaRepository repository;
    @Mock PacienteRepository pacienteRepository;
    @Mock MedicoRepository medicoRepository;
    @Mock MedicamentoRepository medicamentoRepository;
    @Mock UnidadeGestoraRepository unidadeRepository;
    @Mock AppUserRepository appUserRepository;
    @Mock ReceitaMapper mapper;
    @Mock ReceitaItemMapper itemMapper;
    @Mock ApplicationEventPublisher eventPublisher;
    @Mock ImagemReceitaStorageService imagemStorageService;
    @Spy IaProcessamentoRequestFactory iaProcessamentoRequestFactory = new IaProcessamentoRequestFactory();
    @InjectMocks ReceitaServiceImpl service;

    @Test @DisplayName("Cria receita com os relacionamentos obrigatórios")
    void createSucesso() {
        // Arrange
        UUID pacienteId = UUID.randomUUID(), medicoId = UUID.randomUUID(), ugId = UUID.randomUUID(), medId = UUID.randomUUID();
        ReceitaItemRequestDto itemDto = new ReceitaItemRequestDto(medId, java.math.BigDecimal.ONE, 2, "1 ao dia");
        ReceitaRequestDto request = new ReceitaRequestDto("R-1", "HASH-1", LocalDateTime.now(), LocalDate.now().plusDays(10), null, pacienteId, medicoId, ugId, List.of(itemDto));
        Receita entity = new Receita();
        ReceitaItem item = new ReceitaItem();
        ReceitaResponseDto expected = new ReceitaResponseDto(UUID.randomUUID(), "R-1", "HASH-1", null, null, false, true, SituacaoAnalise.NORMAL, "Normal", null, null, List.of(), List.of());
        when(repository.existsByCodigoReceita("R-1")).thenReturn(false);
        when(repository.existsByHashConteudo("HASH-1")).thenReturn(false);
        when(mapper.toModel(request)).thenReturn(entity);
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(new Paciente()));
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(new Medico()));
        when(unidadeRepository.findById(ugId)).thenReturn(Optional.of(new UnidadeGestora()));
        when(medicamentoRepository.findById(medId)).thenReturn(Optional.of(new Medicamento()));
        when(itemMapper.toModel(itemDto)).thenReturn(item);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(expected);
        // Act
        ReceitaResponseDto result = service.create(request);
        // Assert
        assertThat(result).isEqualTo(expected);
        assertThat(entity.getItens()).containsExactly(item);
        assertThat(entity.getUnidadeGestora()).isNotNull();
        verify(eventPublisher).publishEvent(any(com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto.class));
    }

    @Test
    @DisplayName("Cadastra receita com imagem e publica evento após preparar o processamento")
    void createComImagemSucesso() {
        // Arrange
        UUID pacienteId = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        UUID medicamentoId = UUID.randomUUID();
        ReceitaRequestDto request = new ReceitaRequestDto("R-IMG", "HASH-IMG", LocalDateTime.now(),
                LocalDate.now().plusDays(5), null, pacienteId, medicoId, unidadeId,
                List.of(new ReceitaItemRequestDto(medicamentoId, java.math.BigDecimal.ONE, 1, "1 ao dia")));
        Receita entity = new Receita();
        ReceitaItem item = new ReceitaItem();
        ReceitaResponseDto expected = new ReceitaResponseDto(UUID.randomUUID(), "R-IMG", "HASH-IMG", null,
                null, false, true, SituacaoAnalise.NORMAL, "Normal", null, null, List.of(), List.of());
        byte[] imagem = {1, 2, 3};
        when(repository.existsByCodigoReceita("R-IMG")).thenReturn(false);
        when(repository.existsByHashConteudo("HASH-IMG")).thenReturn(false);
        when(appUserRepository.existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
                "user", unidadeId)).thenReturn(true);
        when(imagemStorageService.armazenar(imagem, "image/png")).thenReturn("receitas/imagem.png");
        when(mapper.toModel(request)).thenReturn(entity);
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(new Paciente()));
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(new Medico()));
        when(unidadeRepository.findById(unidadeId)).thenReturn(Optional.of(new UnidadeGestora()));
        when(medicamentoRepository.findById(medicamentoId)).thenReturn(Optional.of(new Medicamento()));
        when(itemMapper.toModel(request.itens().getFirst())).thenReturn(item);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(expected);

        // Act
        ReceitaResponseDto result = service.createComImagem(
                request, imagem, "C:\\uploads\\receita.png", "image/png", "user");

        // Assert
        assertThat(result).isEqualTo(expected);
        assertThat(entity.getProcessamento().getImagemObjectKey()).isEqualTo("receitas/imagem.png");
        assertThat(entity.getProcessamento().getImagemNomeOriginal()).isEqualTo("receita.png");
        verify(eventPublisher, never()).publishEvent(any(com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto.class));
        verify(eventPublisher).publishEvent(any(com.sysprotect.receitasmedicas.event.ReceitaImagemCriadaEvent.class));
        verify(imagemStorageService, never()).remover(anyString());
    }

    @Test
    @DisplayName("Remove a imagem do MinIO quando o cadastro da receita falha")
    void createComImagemRemoveUploadSeFalhar() {
        // Arrange
        ReceitaRequestDto request = new ReceitaRequestDto("R-IMG", "HASH-IMG", LocalDateTime.now(),
                LocalDate.now().plusDays(5), null, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                List.of(new ReceitaItemRequestDto(UUID.randomUUID(), java.math.BigDecimal.ONE, 1, "1 ao dia")));
        byte[] imagem = {1};
        when(repository.existsByCodigoReceita("R-IMG")).thenReturn(false);
        when(repository.existsByHashConteudo("HASH-IMG")).thenReturn(false);
        when(appUserRepository.existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
                "user", request.unidadeGestoraId())).thenReturn(true);
        when(imagemStorageService.armazenar(imagem, "image/png")).thenReturn("receitas/imagem.png");
        when(mapper.toModel(request)).thenReturn(new Receita());
        when(pacienteRepository.findById(request.pacienteId())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> service.createComImagem(request, imagem, "receita.png", "image/png", "user"))
                .isInstanceOf(RegistroNaoEncontradoException.class);
        verify(imagemStorageService).remover("receitas/imagem.png");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Rejeita imagem quando o usuário não tem acesso à unidade gestora")
    void createComImagemUnidadeNaoAutorizada() {
        ReceitaRequestDto request = requisicao(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

        assertThatThrownBy(() -> service.createComImagem(request, new byte[] {1}, "receita.png", "image/png", "user"))
                .isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(imagemStorageService);
        verify(repository, never()).save(any());
    }

    @Test @DisplayName("Recusa código de receita duplicado")
    void createCodigoDuplicado() {
        // Arrange
        ReceitaRequestDto request = new ReceitaRequestDto("R-1", "HASH", LocalDateTime.now(), LocalDate.now().plusDays(1), null, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), List.of(new ReceitaItemRequestDto(UUID.randomUUID(), java.math.BigDecimal.ONE, 1, null)));
        when(repository.existsByCodigoReceita("R-1")).thenReturn(true);
        // Act & Assert
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(RegraDeNegocioException.class);
        verify(repository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test @DisplayName("Atualiza situação de análise")
    void atualizarSituacao() {
        // Arrange
        UUID id = UUID.randomUUID();
        Receita entity = new Receita();
        ReceitaResponseDto expected = new ReceitaResponseDto(id, "R", "H", null, null, false, true, SituacaoAnalise.SUSPEITA, "Suspeita", null, null, List.of(), List.of());
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(expected);
        // Act
        ReceitaResponseDto result = service.atualizarSituacao(id, SituacaoAnalise.SUSPEITA);
        // Assert
        assertThat(result.situacaoAnalise()).isEqualTo(SituacaoAnalise.SUSPEITA);
        assertThat(entity.getSituacaoAnalise()).isEqualTo(SituacaoAnalise.SUSPEITA.getCodigo());
    }

    @Test @DisplayName("Falha ao buscar receita inexistente")
    void findByIdNaoEncontrado() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        // Act & Assert
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test @DisplayName("Lista receitas aplicando todos os filtros informados")
    void findAllComFiltros() {
        // Arrange
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());
        // Act
        Page<ReceitaResponseDto> result = service.findAll(Pageable.unpaged(), " R- ", SituacaoAnalise.NORMAL,
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        // Assert
        assertThat(result).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test @DisplayName("Busca receita existente")
    void findByIdSucesso() {
        // Arrange
        UUID id = UUID.randomUUID();
        Receita entity = new Receita();
        ReceitaResponseDto expected = new ReceitaResponseDto(id, "R", "H", null, null, false, true,
                SituacaoAnalise.NORMAL, "Normal", null, null, List.of(), List.of());
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(expected);
        // Act
        ReceitaResponseDto result = service.findById(id);
        // Assert
        assertThat(result).isEqualTo(expected);
    }

    @Test @DisplayName("Recusa hash de conteúdo duplicado")
    void createHashDuplicado() {
        // Arrange
        ReceitaRequestDto request = requisicao(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        when(repository.existsByCodigoReceita(request.codigoReceita())).thenReturn(false);
        when(repository.existsByHashConteudo(request.hashConteudo())).thenReturn(true);
        // Act & Assert
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(RegraDeNegocioException.class);
        verify(repository, never()).save(any());
    }

    @Test @DisplayName("Falha quando paciente não existe")
    void createPacienteNaoEncontrado() {
        // Arrange
        ReceitaRequestDto request = requisicao(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        when(repository.existsByCodigoReceita(request.codigoReceita())).thenReturn(false);
        when(repository.existsByHashConteudo(request.hashConteudo())).thenReturn(false);
        when(mapper.toModel(request)).thenReturn(new Receita());
        when(pacienteRepository.findById(request.pacienteId())).thenReturn(Optional.empty());
        // Act & Assert
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test @DisplayName("Falha quando médico não existe")
    void createMedicoNaoEncontrado() {
        // Arrange
        ReceitaRequestDto request = requisicao(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        when(repository.existsByCodigoReceita(request.codigoReceita())).thenReturn(false);
        when(repository.existsByHashConteudo(request.hashConteudo())).thenReturn(false);
        when(mapper.toModel(request)).thenReturn(new Receita());
        when(pacienteRepository.findById(request.pacienteId())).thenReturn(Optional.of(new Paciente()));
        when(medicoRepository.findById(request.medicoId())).thenReturn(Optional.empty());
        // Act & Assert
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test @DisplayName("Falha quando unidade gestora não existe")
    void createUnidadeGestoraNaoEncontrada() {
        // Arrange
        ReceitaRequestDto request = requisicao(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        when(repository.existsByCodigoReceita(request.codigoReceita())).thenReturn(false);
        when(repository.existsByHashConteudo(request.hashConteudo())).thenReturn(false);
        when(mapper.toModel(request)).thenReturn(new Receita());
        when(pacienteRepository.findById(request.pacienteId())).thenReturn(Optional.of(new Paciente()));
        when(medicoRepository.findById(request.medicoId())).thenReturn(Optional.of(new Medico()));
        when(unidadeRepository.findById(request.unidadeGestoraId())).thenReturn(Optional.empty());
        // Act & Assert
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test @DisplayName("Exclui receita existente")
    void deleteSucesso() {
        // Arrange
        UUID id = UUID.randomUUID();
        Receita entity = new Receita();
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        // Act
        service.delete(id);
        // Assert
        verify(repository).delete(entity);
    }

    private ReceitaRequestDto requisicao(UUID pacienteId, UUID medicoId, UUID ugId, UUID medicamentoId) {
        return new ReceitaRequestDto("R-TESTE", "HASH-TESTE", LocalDateTime.now(), LocalDate.now().plusDays(10),
                null, pacienteId, medicoId, ugId,
                List.of(new ReceitaItemRequestDto(medicamentoId, java.math.BigDecimal.ONE, 1, null)));
    }

    @Test
    @DisplayName("findAll ignora codigo ausente ou em branco e demais filtros nulos")
    void findAllIgnoraFiltrosOpcionaisAusentes() {
        // Arrange
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());

        // Act
        Page<ReceitaResponseDto> semFiltros = service.findAll(Pageable.unpaged(), null, null, null, null, null);
        Page<ReceitaResponseDto> codigoEmBranco = service.findAll(Pageable.unpaged(), "   ", null, null, null, null);

        // Assert
        assertThat(semFiltros).isEmpty();
        assertThat(codigoEmBranco).isEmpty();
        verify(repository, times(2)).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("Cria receita vencida e marca validade como invalida")
    void createReceitaVencida() {
        // Arrange
        UUID pacienteId = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        UUID medicamentoId = UUID.randomUUID();
        ReceitaItemRequestDto itemDto = new ReceitaItemRequestDto(medicamentoId,
                java.math.BigDecimal.ONE, 1, "1 ao dia");
        ReceitaRequestDto request = new ReceitaRequestDto("R-VENCIDA", "HASH-VENCIDA",
                LocalDateTime.now(), LocalDate.now().minusDays(1), null,
                pacienteId, medicoId, unidadeId, List.of(itemDto));
        Receita entity = new Receita();
        ReceitaItem item = new ReceitaItem();
        ReceitaResponseDto expected = new ReceitaResponseDto(UUID.randomUUID(), "R-VENCIDA",
                "HASH-VENCIDA", null, null, false, false, SituacaoAnalise.NORMAL,
                "Normal", null, null, List.of(), List.of());
        when(repository.existsByCodigoReceita(request.codigoReceita())).thenReturn(false);
        when(repository.existsByHashConteudo(request.hashConteudo())).thenReturn(false);
        when(mapper.toModel(request)).thenReturn(entity);
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(new Paciente()));
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(new Medico()));
        when(unidadeRepository.findById(unidadeId)).thenReturn(Optional.of(new UnidadeGestora()));
        when(medicamentoRepository.findById(medicamentoId)).thenReturn(Optional.of(new Medicamento()));
        when(itemMapper.toModel(itemDto)).thenReturn(item);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(expected);

        // Act
        ReceitaResponseDto result = service.create(request);

        // Assert
        assertThat(result.validadeOk()).isFalse();
        assertThat(entity.getValidadeOk()).isFalse();
        verify(eventPublisher).publishEvent(any(com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto.class));
    }

}
