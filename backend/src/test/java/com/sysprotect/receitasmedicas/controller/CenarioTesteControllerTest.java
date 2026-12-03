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
import com.sysprotect.receitasmedicas.dto.request.CenarioTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CenarioTesteResponseDto;
import com.sysprotect.receitasmedicas.service.CenarioTesteService;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do CenarioTesteController")
class CenarioTesteControllerTest {
    @Mock CenarioTesteService service;

    @AfterEach
    void limparRequestContext() { RequestContextHolder.resetRequestAttributes(); }

    @Test @DisplayName("Lista cenários através do serviço")
    void listar() {
        // Arrange
        CenarioTesteController controller = new CenarioTesteController(service);
        when(service.findAll(any(Pageable.class), isNull(), isNull(), isNull())).thenReturn(Page.empty());
        // Act
        var response = controller.listar(Pageable.unpaged(), null, null, null);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(service).findAll(any(Pageable.class), isNull(), isNull(), isNull());
    }

    @Test @DisplayName("Exclui cenário e responde sem conteúdo")
    void excluir() {
        // Arrange
        CenarioTesteController controller = new CenarioTesteController(service);
        UUID id = UUID.randomUUID();
        // Act
        var response = controller.excluir(id);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(service).delete(id);
    }

    @Test @DisplayName("Busca cenário pelo identificador")
    void buscarPorId() {
        // Arrange
        CenarioTesteController controller = new CenarioTesteController(service);
        UUID id = UUID.randomUUID();
        CenarioTesteResponseDto dto = new CenarioTesteResponseDto(id, UUID.randomUUID(), "Teste", "entrada", true);
        when(service.findById(id)).thenReturn(dto);
        // Act
        var response = controller.buscarPorId(id);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }

    @Test @DisplayName("Cria cenário e retorna localização do recurso")
    void criar() {
        // Arrange
        MockHttpServletRequest requestServlet = new MockHttpServletRequest("POST", "/api/v1/cenarios-teste");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(requestServlet));
        CenarioTesteController controller = new CenarioTesteController(service);
        UUID id = UUID.randomUUID(), condicaoId = UUID.randomUUID();
        var request = new CenarioTesteRequestDto(condicaoId, "Teste", "entrada", true);
        var dto = new CenarioTesteResponseDto(id, condicaoId, "Teste", "entrada", true);
        when(service.create(request)).thenReturn(dto);
        // Act
        var response = controller.criar(request);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(dto);
        assertThat(response.getHeaders().getLocation()).hasPath("/api/v1/cenarios-teste/" + id);
    }

    @Test @DisplayName("Atualiza cenário pelo identificador")
    void atualizar() {
        // Arrange
        CenarioTesteController controller = new CenarioTesteController(service);
        UUID id = UUID.randomUUID(), condicaoId = UUID.randomUUID();
        var request = new CenarioTesteRequestDto(condicaoId, "Atualizado", "entrada", false);
        var dto = new CenarioTesteResponseDto(id, condicaoId, "Atualizado", "entrada", false);
        when(service.update(id, request)).thenReturn(dto);
        // Act
        var response = controller.atualizar(id, request);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }
}
