package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.service.IaProcessamentoService;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do IaProcessamentoController")
class IaProcessamentoControllerTest {

    @Mock
    private IaProcessamentoService iaProcessamentoService;

    @InjectMocks
    private IaProcessamentoController controller;

    @Test
    @DisplayName("Deve aceitar solicitação e retornar identificador")
    void deveAceitarSolicitacaoDeProcessamento() {
        // Arrange
        IaProcessamentoRequestDto request = new IaProcessamentoRequestDto(
                null, UUID.randomUUID(), "REC-001", "hash", null, null, null,
                true, true, null, null, null, null, null, null, null, null,
                null, true, null, null, null, List.of()
        );
        UUID sguid = UUID.randomUUID();
        when(iaProcessamentoService.enviarParaProcessamento(request)).thenReturn(sguid);

        // Act
        ResponseEntity<UUID> resposta = controller.processar(request);

        // Assert
        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(resposta.getBody()).isEqualTo(sguid);
        verify(iaProcessamentoService).enviarParaProcessamento(request);
    }

    @Test
    @DisplayName("Deve aceitar JSON sem flags opcionais e retornar 202 com UUID")
    void deveAceitarJsonSemFlagsOpcionais() throws Exception {
        UUID receitaId = UUID.randomUUID();
        UUID medicamentoId = UUID.randomUUID();
        UUID sguid = UUID.randomUUID();
        when(iaProcessamentoService.enviarParaProcessamento(any(IaProcessamentoRequestDto.class)))
                .thenReturn(sguid);

        String json = """
                {
                  "receitaId": "%s",
                  "codigoReceita": "REC-API-001",
                  "medicamentos": [
                    {
                      "medicamentoId": "%s",
                      "nome": "Medicamento de teste"
                    }
                  ]
                }
                """.formatted(receitaId, medicamentoId);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockMvc.perform(post("/api/v1/ia/processar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isAccepted())
                .andExpect(content().string("\"" + sguid + "\""));

        ArgumentCaptor<IaProcessamentoRequestDto> requestCaptor =
                ArgumentCaptor.forClass(IaProcessamentoRequestDto.class);
        verify(iaProcessamentoService).enviarParaProcessamento(requestCaptor.capture());
        assertThat(requestCaptor.getValue().receitaId()).isEqualTo(receitaId);
        assertThat(requestCaptor.getValue().codigoReceita()).isEqualTo("REC-API-001");
        assertThat(requestCaptor.getValue().assinaturaValida()).isFalse();
        assertThat(requestCaptor.getValue().validadeOk()).isFalse();
        assertThat(requestCaptor.getValue().crmAtivo()).isFalse();
        assertThat(requestCaptor.getValue().medicamentos().get(0).medicamentoId())
                .isEqualTo(medicamentoId);
        assertThat(requestCaptor.getValue().medicamentos().get(0).controlado()).isFalse();
    }

    @Test
    @DisplayName("Deve rejeitar JSON sem receitaId antes de chamar o serviço")
    void deveRejeitarJsonSemReceitaId() throws Exception {
        String json = """
                {
                  "codigoReceita": "REC-API-001",
                  "medicamentos": []
                }
                """;
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockMvc.perform(post("/api/v1/ia/processar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(iaProcessamentoService);
    }
}
