package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sysprotect.receitasmedicas.dto.response.ReceitaImagemProcessamentoResponseDto;
import com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita;
import com.sysprotect.receitasmedicas.service.ReceitaImagemProcessamentoService;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ReceitaImagemProcessamentoController")
class ReceitaImagemProcessamentoControllerTest {

    @Mock private ReceitaImagemProcessamentoService processamentoService;

    @Test
    @DisplayName("Consulta o estado do processamento da receita")
    void consultaEstadoDoProcessamento() {
        // Arrange
        ReceitaImagemProcessamentoController controller = new ReceitaImagemProcessamentoController(processamentoService);
        UUID receitaId = UUID.randomUUID();
        ReceitaImagemProcessamentoResponseDto resposta = new ReceitaImagemProcessamentoResponseDto(
                receitaId, StatusProcessamentoReceita.CONCLUIDO, "OCR", "Gemini", 1, null, null);
        when(processamentoService.consultar(receitaId)).thenReturn(resposta);

        // Act
        var response = controller.consultar(receitaId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(resposta);
    }

    @Test
    @DisplayName("Solicita reprocessamento assíncrono da receita")
    void solicitaReprocessamento() {
        // Arrange
        ReceitaImagemProcessamentoController controller = new ReceitaImagemProcessamentoController(processamentoService);
        UUID receitaId = UUID.randomUUID();

        // Act
        var response = controller.reprocessar(receitaId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        verify(processamentoService).reprocessar(receitaId);
    }
}
