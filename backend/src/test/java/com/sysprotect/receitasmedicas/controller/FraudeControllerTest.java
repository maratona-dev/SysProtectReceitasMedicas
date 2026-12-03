package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import com.sysprotect.receitasmedicas.service.FraudeService;
import com.sysprotect.receitasmedicas.dto.response.FraudeResponseDto;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do FraudeController")
class FraudeControllerTest {
    @Mock FraudeService service;
    @Test @DisplayName("Lista fraudes através do serviço")
    void listar() {
        // Arrange
        FraudeController controller = new FraudeController(service);
        when(service.findAll(any(Pageable.class), isNull(), isNull(), isNull())).thenReturn(Page.empty());
        // Act
        var response = controller.listar(Pageable.unpaged(), null, null, null);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(service).findAll(any(Pageable.class), isNull(), isNull(), isNull());
    }
    @Test @DisplayName("Lista fraudes associadas à receita")
    void listarPorReceita() {
        // Arrange
        FraudeController controller = new FraudeController(service);
        UUID receitaId = UUID.randomUUID();
        when(service.findByReceitaId(receitaId)).thenReturn(List.of());
        // Act
        var response = controller.listarPorReceita(receitaId);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
        verify(service).findByReceitaId(receitaId);
    }

    @Test @DisplayName("Busca ocorrência de fraude pelo identificador")
    void buscarPorId() {
        // Arrange
        FraudeController controller = new FraudeController(service);
        UUID id = UUID.randomUUID();
        FraudeResponseDto dto = new FraudeResponseDto(id, UUID.randomUUID(), null, "fraude", 2, null, null, false);
        when(service.findById(id)).thenReturn(dto);
        // Act
        var response = controller.buscarPorId(id);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }

    @Test @DisplayName("Atualiza estado de resolução da fraude")
    void atualizarResolucao() {
        // Arrange
        FraudeController controller = new FraudeController(service);
        UUID id = UUID.randomUUID();
        FraudeResponseDto dto = new FraudeResponseDto(id, UUID.randomUUID(), null, "fraude", 2, null, null, true);
        when(service.atualizarResolucao(id, true)).thenReturn(dto);
        // Act
        var response = controller.atualizarResolucao(id, true);
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }
}
