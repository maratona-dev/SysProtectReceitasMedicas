package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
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
import com.sysprotect.receitasmedicas.dto.request.CondicaoTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CondicaoTesteResponseDto;
import com.sysprotect.receitasmedicas.service.CondicaoTesteService;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do CondicaoTesteController")
class CondicaoTesteControllerTest {
    @Mock CondicaoTesteService service;
    @AfterEach
    void limparRequestContext() { RequestContextHolder.resetRequestAttributes(); }
    @Test @DisplayName("Lista condições através do serviço")
    void listar() {
        // Arrange
        CondicaoTesteController controller = new CondicaoTesteController(service);
        when(service.findAll(any(Pageable.class), isNull(), isNull(), isNull())).thenReturn(Page.empty());
        // Act
        var response = controller.listar(Pageable.unpaged(), null, null, null);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(service).findAll(any(Pageable.class), isNull(), isNull(), isNull());
    }
    @Test @DisplayName("Exclui condição e responde sem conteúdo")
    void excluir() {
        // Arrange
        CondicaoTesteController controller = new CondicaoTesteController(service);
        UUID id = UUID.randomUUID();
        // Act
        var response = controller.excluir(id);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(service).delete(id);
    }

    @Test @DisplayName("Busca condição pelo identificador")
    void buscarPorId() {
        // Arrange
        CondicaoTesteController controller = new CondicaoTesteController(service);
        UUID id = UUID.randomUUID();
        var dto = new CondicaoTesteResponseDto(id, UUID.randomUUID(), null, "crm", "EQ", "1", true);
        when(service.findById(id)).thenReturn(dto);
        // Act
        var response = controller.buscarPorId(id);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }

    @Test @DisplayName("Cria condição e retorna localização do recurso")
    void criar() {
        // Arrange
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/v1/condicoes-teste")));
        CondicaoTesteController controller = new CondicaoTesteController(service);
        UUID id = UUID.randomUUID(), tipoId = UUID.randomUUID();
        var request = new CondicaoTesteRequestDto(tipoId, "crm", "EQ", "1", true);
        var dto = new CondicaoTesteResponseDto(id, tipoId, null, "crm", "EQ", "1", true);
        when(service.create(request)).thenReturn(dto);
        // Act
        var response = controller.criar(request);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(dto);
        assertThat(response.getHeaders().getLocation()).hasPath("/api/v1/condicoes-teste/" + id);
    }

    @Test @DisplayName("Atualiza condição pelo identificador")
    void atualizar() {
        // Arrange
        CondicaoTesteController controller = new CondicaoTesteController(service);
        UUID id = UUID.randomUUID(), tipoId = UUID.randomUUID();
        var request = new CondicaoTesteRequestDto(tipoId, "crm", "EQ", "1", false);
        var dto = new CondicaoTesteResponseDto(id, tipoId, null, "crm", "EQ", "1", false);
        when(service.update(id, request)).thenReturn(dto);
        // Act
        var response = controller.atualizar(id, request);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }
}
