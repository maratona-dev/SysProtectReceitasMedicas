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
import com.sysprotect.receitasmedicas.dto.request.TalaoSuspensoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoSuspensoResponseDto;
import com.sysprotect.receitasmedicas.service.TalaoSuspensoService;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do TalaoSuspensoController")
class TalaoSuspensoControllerTest {
    @Mock TalaoSuspensoService service;
    @AfterEach
    void limparRequestContext() { RequestContextHolder.resetRequestAttributes(); }
    @Test @DisplayName("Lista talões suspensos através do serviço")
    void listar() {
        // Arrange
        TalaoSuspensoController controller = new TalaoSuspensoController(service);
        when(service.findAll(any(Pageable.class), isNull(), isNull())).thenReturn(Page.empty());
        // Act
        var response = controller.listar(Pageable.unpaged(), null, null);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(service).findAll(any(Pageable.class), isNull(), isNull());
    }
    @Test @DisplayName("Exclui talão suspenso e responde sem conteúdo")
    void excluir() {
        // Arrange
        TalaoSuspensoController controller = new TalaoSuspensoController(service);
        UUID id = UUID.randomUUID();
        // Act
        var response = controller.excluir(id);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(service).delete(id);
    }

    @Test @DisplayName("Busca talão suspenso pelo identificador")
    void buscarPorId() {
        // Arrange
        TalaoSuspensoController controller = new TalaoSuspensoController(service);
        UUID id = UUID.randomUUID();
        TalaoSuspensoResponseDto dto = response(id);
        when(service.findById(id)).thenReturn(dto);
        // Act
        var result = controller.buscarPorId(id);
        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(dto);
    }

    @Test @DisplayName("Cria talão suspenso e retorna localização")
    void criar() {
        // Arrange
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest("POST", "/api/v1/taloes-suspensos")));
        TalaoSuspensoController controller = new TalaoSuspensoController(service);
        UUID id = UUID.randomUUID();
        TalaoSuspensoRequestDto request = new TalaoSuspensoRequestDto(UUID.randomUUID(), "A", 1, 10, null);
        TalaoSuspensoResponseDto dto = response(id);
        when(service.create(request)).thenReturn(dto);
        // Act
        var result = controller.criar(request);
        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isEqualTo(dto);
        assertThat(result.getHeaders().getLocation()).hasPath("/api/v1/taloes-suspensos/" + id);
    }

    @Test @DisplayName("Atualiza talão suspenso pelo identificador")
    void atualizar() {
        // Arrange
        TalaoSuspensoController controller = new TalaoSuspensoController(service);
        UUID id = UUID.randomUUID();
        TalaoSuspensoRequestDto request = new TalaoSuspensoRequestDto(UUID.randomUUID(), "B", 2, 20, null);
        TalaoSuspensoResponseDto dto = response(id);
        when(service.update(id, request)).thenReturn(dto);
        // Act
        var result = controller.atualizar(id, request);
        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(dto);
    }

    private TalaoSuspensoResponseDto response(UUID id) {
        return new TalaoSuspensoResponseDto(id, null, "A", 1, 10, null, null, null, LocalDateTime.now(), null);
    }
}
