package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import java.time.LocalDateTime;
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
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import com.sysprotect.receitasmedicas.dto.request.TalaoAtivoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoAtivoResponseDto;
import com.sysprotect.receitasmedicas.service.TalaoAtivoService;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do TalaoAtivoController")
class TalaoAtivoControllerTest {
    @Mock TalaoAtivoService service;
    @AfterEach
    void limparRequestContext() { RequestContextHolder.resetRequestAttributes(); }
    @Test @DisplayName("Lista talões ativos através do serviço")
    void listar() {
        // Arrange
        TalaoAtivoController controller = new TalaoAtivoController(service);
        when(service.findAll(any(Pageable.class), isNull(), isNull())).thenReturn(Page.empty());
        // Act
        var response = controller.listar(Pageable.unpaged(), null, null);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(service).findAll(any(Pageable.class), isNull(), isNull());
    }
    @Test @DisplayName("Exclui talão ativo e responde sem conteúdo")
    void excluir() {
        // Arrange
        TalaoAtivoController controller = new TalaoAtivoController(service);
        UUID id = UUID.randomUUID();
        // Act
        var response = controller.excluir(id);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(service).delete(id);
    }

    @Test @DisplayName("Busca talão ativo pelo identificador")
    void buscarPorId() {
        // Arrange
        TalaoAtivoController controller = new TalaoAtivoController(service);
        UUID id = UUID.randomUUID();
        TalaoAtivoResponseDto dto = response(id);
        when(service.findById(id)).thenReturn(dto);
        // Act
        var result = controller.buscarPorId(id);
        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(dto);
    }

    @Test @DisplayName("Cria talão ativo e retorna localização")
    void criar() {
        // Arrange
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest("POST", "/api/v1/taloes-ativos")));
        TalaoAtivoController controller = new TalaoAtivoController(service);
        UUID id = UUID.randomUUID();
        TalaoAtivoRequestDto request = new TalaoAtivoRequestDto(UUID.randomUUID(), "A", 1, 10, null);
        TalaoAtivoResponseDto dto = response(id);
        when(service.create(request)).thenReturn(dto);
        // Act
        var result = controller.criar(request);
        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isEqualTo(dto);
        assertThat(result.getHeaders().getLocation()).hasPath("/api/v1/taloes-ativos/" + id);
    }

    @Test @DisplayName("Atualiza talão ativo pelo identificador")
    void atualizar() {
        // Arrange
        TalaoAtivoController controller = new TalaoAtivoController(service);
        UUID id = UUID.randomUUID();
        TalaoAtivoRequestDto request = new TalaoAtivoRequestDto(UUID.randomUUID(), "B", 2, 20, null);
        TalaoAtivoResponseDto dto = response(id);
        when(service.update(id, request)).thenReturn(dto);
        // Act
        var result = controller.atualizar(id, request);
        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(dto);
    }

    private TalaoAtivoResponseDto response(UUID id) {
        return new TalaoAtivoResponseDto(id, null, "A", 1, 10, null, null, null, LocalDateTime.now(), null);
    }
}
