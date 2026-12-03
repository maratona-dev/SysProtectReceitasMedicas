package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import com.sysprotect.receitasmedicas.dto.request.ReceitaItemRequestDto;
import com.sysprotect.receitasmedicas.dto.request.ReceitaRequestDto;
import com.sysprotect.receitasmedicas.dto.response.ReceitaResponseDto;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.service.ReceitaService;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ReceitaController")
class ReceitaControllerTest {
    @Mock ReceitaService service;
    @AfterEach
    void limparRequestContext() { RequestContextHolder.resetRequestAttributes(); }
    @Test @DisplayName("Lista receitas através do serviço")
    void listar() {
        // Arrange
        ReceitaController controller = new ReceitaController(service);
        when(service.findAll(any(Pageable.class), isNull(), isNull(), isNull(), isNull(), isNull())).thenReturn(Page.empty());
        // Act
        var response = controller.listar(Pageable.unpaged(), null, null, null, null, null);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(service).findAll(any(Pageable.class), isNull(), isNull(), isNull(), isNull(), isNull());
    }
    @Test @DisplayName("Atualiza situação da receita")
    void atualizarSituacao() {
        // Arrange
        ReceitaController controller = new ReceitaController(service);
        UUID id = UUID.randomUUID();
        var body = new com.sysprotect.receitasmedicas.dto.request.AtualizarSituacaoReceitaRequestDto(SituacaoAnalise.SUSPEITA);
        // Act
        var response = controller.atualizarSituacao(id, body);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(service).atualizarSituacao(id, SituacaoAnalise.SUSPEITA);
    }

    @Test @DisplayName("Busca receita pelo identificador")
    void buscarPorId() {
        // Arrange
        ReceitaController controller = new ReceitaController(service);
        UUID id = UUID.randomUUID();
        ReceitaResponseDto dto = response(id);
        when(service.findById(id)).thenReturn(dto);
        // Act
        var result = controller.buscarPorId(id);
        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(dto);
    }

    @Test @DisplayName("Cria receita e retorna localização do recurso")
    void criar() {
        // Arrange
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/v1/receitas")));
        ReceitaController controller = new ReceitaController(service);
        UUID id = UUID.randomUUID();
        ReceitaRequestDto request = new ReceitaRequestDto("R-1", "HASH", LocalDateTime.now(), LocalDate.now().plusDays(1),
                null, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                List.of(new ReceitaItemRequestDto(UUID.randomUUID(), java.math.BigDecimal.ONE, 1, null)));
        ReceitaResponseDto dto = response(id);
        when(service.create(request)).thenReturn(dto);
        // Act
        var result = controller.criar(request);
        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isEqualTo(dto);
        assertThat(result.getHeaders().getLocation()).hasPath("/api/v1/receitas/" + id);
    }

    @Test
    @DisplayName("Aceita receita com imagem para processamento OCR")
    void criarComImagem() throws Exception {
        // Arrange
        ReceitaController controller = new ReceitaController(service);
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("user");
        ReceitaRequestDto request = new ReceitaRequestDto("R-IMG", "HASH-IMG", LocalDateTime.now(),
                LocalDate.now().plusDays(1), null, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                List.of(new ReceitaItemRequestDto(UUID.randomUUID(), java.math.BigDecimal.ONE, 1, null)));
        UUID receitaId = UUID.randomUUID();
        when(service.createComImagem(eq(request), any(), eq("receita.png"), eq("image/png"), eq("user")))
                .thenReturn(response(receitaId));
        MockMultipartFile imagem = new MockMultipartFile("imagem", "receita.png", "image/png", new byte[] {1, 2});

        // Act
        var result = controller.criarComImagem(request, imagem, authentication);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(result.getBody().receitaId()).isEqualTo(receitaId);
        assertThat(result.getBody().status()).isEqualTo(
                com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita.PENDENTE);
        verify(service).createComImagem(eq(request), any(), eq("receita.png"), eq("image/png"), eq("user"));
    }

    @Test @DisplayName("Exclui receita e responde sem conteúdo")
    void excluir() {
        // Arrange
        ReceitaController controller = new ReceitaController(service);
        UUID id = UUID.randomUUID();
        // Act
        var result = controller.excluir(id);
        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(service).delete(id);
    }

    private ReceitaResponseDto response(UUID id) {
        return new ReceitaResponseDto(id, "R-1", "HASH", LocalDateTime.now(), LocalDate.now().plusDays(1),
                false, true, SituacaoAnalise.NORMAL, "Normal", null, null, List.of(), List.of());
    }
}
