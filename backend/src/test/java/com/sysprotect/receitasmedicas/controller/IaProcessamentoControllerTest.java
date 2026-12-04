package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.IaProcessamentoStatusResponseDto;
import com.sysprotect.receitasmedicas.enums.StatusIaProcessamento;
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
        when(iaProcessamentoService.enviarParaProcessamento(request, "usuario-teste")).thenReturn(sguid);

        // Act
        ResponseEntity<UUID> resposta = controller.processar(
                request,
                User.withUsername("usuario-teste").password("senha").roles("USER").build());

        // Assert
        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(resposta.getBody()).isEqualTo(sguid);
        verify(iaProcessamentoService).enviarParaProcessamento(request, "usuario-teste");
    }

    @Test
    @DisplayName("Deve aceitar JSON sem flags opcionais e retornar 202 com UUID")
    void deveAceitarJsonSemFlagsOpcionais() throws Exception {
        UUID receitaId = UUID.randomUUID();
        UUID medicamentoId = UUID.randomUUID();
        UUID sguid = UUID.randomUUID();
        when(iaProcessamentoService.enviarParaProcessamento(
                any(IaProcessamentoRequestDto.class), org.mockito.ArgumentMatchers.isNull()))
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
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();

        mockMvc.perform(post("/api/v1/ia/processar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isAccepted())
                .andExpect(content().string("\"" + sguid + "\""));

        ArgumentCaptor<IaProcessamentoRequestDto> requestCaptor =
                ArgumentCaptor.forClass(IaProcessamentoRequestDto.class);
        verify(iaProcessamentoService).enviarParaProcessamento(
                requestCaptor.capture(), org.mockito.ArgumentMatchers.isNull());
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
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();

        mockMvc.perform(post("/api/v1/ia/processar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(iaProcessamentoService);
    }

    @Test
    @DisplayName("Consulta status do processamento usando usuário autenticado")
    void deveConsultarStatusDoProcessamento() {
        UUID sguid = UUID.randomUUID();
        IaProcessamentoStatusResponseDto statusDto = new IaProcessamentoStatusResponseDto(
                sguid, UUID.randomUUID(), StatusIaProcessamento.PENDENTE,
                null, null, 0, null, null);
        when(iaProcessamentoService.consultar(sguid, "usuario-teste")).thenReturn(statusDto);

        ResponseEntity<IaProcessamentoStatusResponseDto> resposta = controller.consultar(
                sguid,
                User.withUsername("usuario-teste").password("senha").roles("USER").build());

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resposta.getBody()).isEqualTo(statusDto);
        verify(iaProcessamentoService).consultar(sguid, "usuario-teste");
    }

    @Test
    @DisplayName("Consulta o processamento mais recente pelo ID da receita")
    void deveConsultarStatusMaisRecentePorReceita() {
        UUID receitaId = UUID.randomUUID();
        IaProcessamentoStatusResponseDto statusDto = new IaProcessamentoStatusResponseDto(
                UUID.randomUUID(), receitaId, StatusIaProcessamento.PROCESSANDO,
                null, null, 1, null, null);
        when(iaProcessamentoService.consultarPorReceita(receitaId)).thenReturn(statusDto);

        ResponseEntity<IaProcessamentoStatusResponseDto> resposta =
                controller.consultarPorReceita(receitaId);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resposta.getBody()).isEqualTo(statusDto);
        verify(iaProcessamentoService).consultarPorReceita(receitaId);
    }

    @Test
    @DisplayName("Expõe a consulta por receita no endpoint usado pela tela de análise")
    void endpointDeConsultaPorReceita() throws Exception {
        UUID receitaId = UUID.randomUUID();
        IaProcessamentoStatusResponseDto statusDto = new IaProcessamentoStatusResponseDto(
                UUID.randomUUID(), receitaId, StatusIaProcessamento.PROCESSANDO,
                null, null, 1, null, null);
        when(iaProcessamentoService.consultarPorReceita(receitaId)).thenReturn(statusDto);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockMvc.perform(get("/api/v1/ia/receitas/{receitaId}", receitaId))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.receitaId").value(receitaId.toString()))
                .andExpect(jsonPath("$.status").value("PROCESSANDO"));
    }
}
